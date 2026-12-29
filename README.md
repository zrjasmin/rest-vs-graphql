# REST vs. GraphQL: does the API paradigm really matter?

> **Is REST or GraphQL faster? Wrong question. The data access layer decides.**

Bachelor thesis (B.Sc. Computer Science, IU International University, 2026): an empirical comparison of REST and GraphQL in a Spring Boot application, with a focus on ORM-based data access and the N+1 problem.

## TL;DR

- **Same service and persistence layer, same speed:** REST and GraphQL perform almost identically (39.7 ms vs. 39.8 ms on average).
- **Naive data access dominates performance:** the naive REST variant runs **325 SQL queries per request**, the optimized one **5**. The average response time drops by about **87 %**.
- **Takeaway:** look at the data access layer before blaming (or choosing) the API paradigm.

*Numbers: course summary use case (UC1), medium dataset, 10 virtual users.*

## Key results

UC1 (course summary), medium dataset, 10 virtual users:

| Variant | Avg (ms) | P95 (ms) | SQL queries / request |
|---|---:|---:|---:|
| Standard REST | 39.7 | 72.9 | 5 |
| Standard GraphQL | 39.8 | 72.1 | 5 |
| REST naive | 374.7 | 609.5 | 325 |
| REST optimized | 48.3 | 90.2 | 5 |
| GraphQL naive | 439.4 | 712.1 | 329 |
| GraphQL optimized | 57.4 | 112.3 | 9 |

> **Note:** The response times are preliminary. They come from the thesis and are currently being re-checked against the raw k6 output. The SQL query counts have been reproduced with the code in this repository.

Test environment: Windows, Intel Core i5-1135G7, 8 GB RAM, all services in Docker on one machine.

## Study design

Three Spring Boot applications provide six API variants. All of them use the same PostgreSQL schema and the same deterministic seed data.

| Variant | Application | How it accesses data |
|---|---|---|
| Standard REST / Standard GraphQL | `api-standard` | Shared service and repository layer. Only the API adapter differs (REST controller vs. GraphQL controller). |
| REST naive | `api-optimized-rest` | Loads entities in loops, one query per parent (N+1), and counts them in Java |
| REST optimized | `api-optimized-rest` | One aggregated JPQL query per metric (`count` + `group by`) |
| GraphQL naive | `api-optimized-graphql` | Same N+1 loops, called from separate field resolvers |
| GraphQL optimized | `api-optimized-graphql` | Batched field resolvers (`@BatchMapping`) on top of aggregated queries |

- **Standard** isolates the effect of the API paradigm.
- **Naive vs. optimized** isolates the effect of data access.

### Use cases

- **UC1, course summary** (instructor view): all courses of an instructor with enrollment, assignment and submission counts
- **UC2, course overview** (student view): one course with its lessons, assignment counts and the student's progress

The domain is a simplified learning platform with users, courses, enrollments, lessons, assignments and submissions.

### Datasets

| | Small | Medium |
|---|---:|---:|
| Courses | 5 | 30 |
| Lessons | 25 | 300 |
| Assignments | 75 | 1,500 |
| Submissions | 300 | 60,000 |

### Metrics

- Response time: average, median, P90, P95, max
- SQL queries per request, counted on the server and sent to k6 in the `X-SQL-Statements` response header
- Payload size per response
- Implementation complexity: lines of code (`cloc`), files, endpoints and resolvers
- Extensibility: lines and files changed to add a new feature

## Where do 325 queries come from?

In the medium dataset, the instructor has 6 courses with 50 assignments each. To count submissions, the naive variant runs one query per course and then one more per assignment:

```java
for (Long courseId : courseIds) {
    int count = 0;
    var assignments = assignmentRepository.findByCourse_Id(courseId);
    for (var a : assignments) {
        count += submissionRepository.findByAssignment_Id(a.getId()).size();
    }
    result.put(courseId, count);
}
```

This loop alone causes 306 queries (6 + 6 × 50). It also loads 12,000 submission entities just to count them. The optimized variant lets the database do the counting in a single query:

```java
em.createQuery("""
    select s.assignment.lesson.course.id, count(s.id)
    from Submission s
    where s.assignment.lesson.course.id in :courseIds
    group by s.assignment.lesson.course.id
""", Object[].class)
```

| Step | Naive | Optimized |
|---|---:|---:|
| Load courses | 1 | 1 |
| Count enrollments | 6 | 1 |
| Count active / completed enrollments | 6 | 1 |
| Count assignments | 6 | 1 |
| Count submissions | 306 | 1 |
| **Total (REST)** | **325** | **5** |

### Why does GraphQL need 4 more queries?

Each GraphQL field has its own resolver. The four count fields all need the course IDs, so each of them loads the courses again: 325 + 4 = 329 and 5 + 4 = 9.

```java
@BatchMapping(typeName = "InstructorCourseSummary", field = "submissionCountsByCourse")
public Map<InstructorCourseSummaryRef, List<CourseCountModel>> submissionCountsByCourse(
        List<InstructorCourseSummaryRef> refs) {
    return service.getSubmissionCountsByCourseByRefs(refs);
}
```

`@BatchMapping` is Spring's shortcut for a DataLoader: it resolves a field for many parent objects in one call. UC1 requests only one parent object, so here the big improvement comes from the aggregated queries, not from batching.

## Extensibility experiment

A new field, `nextAssignment` (the next due assignment including days left), was added to every variant. Production code changed, without tests:

| Module | Files | Lines added |
|---|---:|---:|
| `api-optimized-rest` | 4 | 88 |
| `api-optimized-graphql` | 7 | 174 |
| `api-standard` (REST and GraphQL) | 7 | 114 |
| `core` (shared, including the GraphQL schema) | 4 | 29 |

The REST change touched the response DTO, the service and the two query adapters. GraphQL also needed a new model and changes in the naive and optimized versions of both the resolvers and the services.

See the full diff: [`9c472d4...ed51479`](https://github.com/zrjasmin/rest-vs-graphql/compare/9c472d4...ed51479)

## Tech stack

Java 21 · Spring Boot 3.2.2 · Spring for GraphQL · Spring Data JPA / Hibernate · Flyway · PostgreSQL 16 · Testcontainers · Docker Compose · k6 · cloc

## Project structure

```
├── core/                    # entities, repositories, query interfaces, GraphQL schema, seed data, SQL counter
├── api-standard/            # REST and GraphQL on a shared service layer
├── api-optimized-rest/      # REST naive + optimized
├── api-optimized-graphql/   # GraphQL naive + optimized
├── loadtest/scripts/        # k6 load tests
├── docker-compose.yml       # database, applications and k6
└── .env.small / .env.medium # dataset configuration
```

## Getting started

You only need Docker. Java, Maven and k6 run in containers. Ports 5432 and 8080–8082 must be free.

The example runs **REST optimized** with the medium dataset. Run all commands in the repository root.

**1. Choose a variant**

```bash
# macOS / Linux
export APP_REPO_MODE=optimized
```

```powershell
# Windows (PowerShell)
$env:APP_REPO_MODE="optimized"
```

| Variant | Variable | Service |
|---|---|---|
| Standard REST | `APP_API_MODE=rest` | `api-standard` |
| Standard GraphQL | `APP_API_MODE=graphql` | `api-standard` |
| REST naive | `APP_REPO_MODE=naive` | `api-optimized-rest` |
| REST optimized | `APP_REPO_MODE=optimized` | `api-optimized-rest` |
| GraphQL naive | `APP_REPO_MODE=naive` | `api-optimized-graphql` |
| GraphQL optimized | `APP_REPO_MODE=optimized` | `api-optimized-graphql` |

**2. Start the database and the application**

```bash
docker compose --env-file .env.medium up -d --build postgres api-optimized-rest
```

The first build takes a few minutes. The application creates the test data on startup. Continue once the log contains `Seed done`:

```bash
docker logs ba-api-optimized-rest
```

**3. Run a load test**

```bash
docker compose --env-file .env.medium run --rm --no-deps k6 run -e BASE_URL=http://api-optimized-rest:8080 -e VUS=10 -e ITERATIONS=300 /loadtest/scripts/uc_summary_rest.js
```

`BASE_URL` is always `http://<service>:8080`, because k6 runs inside the Docker network. In the output, `sql_count` should be 5.

**4. Clean up before switching variants**

```bash
docker compose --env-file .env.medium down -v
```

### Which script for which variant?

| Use case | REST (all variants) | Standard GraphQL | GraphQL naive and optimized |
|---|---|---|---|
| UC1, course summary | `uc_summary_rest.js` | `uc_summary_graphql_standard.js` | `uc_summary_graphql_optimized.js` |
| UC2, course overview | `uc_overview_rest.js` | `uc_overview_graphql_standard.js` | `uc_overview_graphql_optimized.js` |

- The `_optimized` scripts belong to the application `api-optimized-graphql` and measure both naive and optimized. `APP_REPO_MODE` selects the variant.
- UC2 needs a student ID that exists in the dataset: add `-e STUDENT_ID=28 -e USER_ID=28` for medium or `12` instead of `28` for small.
- Always set `VUS` and `ITERATIONS`, because the scripts have different defaults.

## Limitations

- Simplified domain model and two read-only use cases
- Local test environment: a single machine, no real network latency, no distributed setup
- No second-level cache
- The results are indicative and not universally valid

## What I learned

- **Count queries, not just milliseconds.** The number of SQL queries per request shows an N+1 problem immediately and does not depend on the machine.
- **GraphQL moves complexity to the server.** Independent field resolvers are flexible, but they can load the same data more than once.
- **A fair benchmark needs a controlled baseline.** Only the shared service layer in `api-standard` makes it possible to separate the API paradigm from the data access.

## Author

Jasmin Zimmer · [GitHub](https://github.com/zrjasmin)
