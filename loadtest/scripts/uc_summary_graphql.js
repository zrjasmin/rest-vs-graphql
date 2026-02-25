import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";


const BASE_URL = __ENV.BASE_URL || "http://api-standard:8080";
const INSTRUCTOR_ID = __ENV.INSTRUCTOR_ID || "1";

const payloadSize = new Trend('payload_size');


const sqlCountTrend = new Trend("sql_count");
const sqlTimeTrend = new Trend("sql_time_ms");

export default function () {
  const query = `
    query($instructorId: ID!) {
      instructorCourseSummary(instructorId: $instructorId) {
        instructorId
        courses { id title description}
        enrollmentCountsByCourseId { courseId count }
        statusCountsByCourseId { courseId status { active completed } }
        assignmentCountsByCourseId { courseId count }
        submissionCountsByCourseId { courseId count }
      }
    }
  `;

  const payload = JSON.stringify({
    query,
    variables: { instructorId: INSTRUCTOR_ID },
  });

  const res = http.post(`${BASE_URL}/graphql`, payload, {
    headers: { "Content-Type": "application/json" },
    tags: { api: "GraphQL", uc: "CourseSummary" },
  });

  check(res, {
    "GQL status is 200": (r) => r.status === 200,
    "GQL has no errors": (r) => !r.json("errors"),
  });

  const sqlCount =
    res.headers["X-SQL-Count"] || res.headers["x-sql-count"];

  const sqlTime =
    res.headers["X-SQL-Time-Ms"] || res.headers["x-sql-time-ms"];

    if (res.status !== 200) {
      console.error(`Non-200: status=${res.status} body=${res.body}`);
    }
  if (h !== undefined) {
      const v = parseInt(Array.isArray(h) ? h[0] : h, 10);
      if (!Number.isNaN(v)) {
        sqlCountTrend.add(v);
      }
    }
  payloadSize.add(res.body.length);
}
