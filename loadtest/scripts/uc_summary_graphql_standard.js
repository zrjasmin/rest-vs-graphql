import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://api-standard:8080";
const INSTRUCTOR_ID = __ENV.INSTRUCTOR_ID || "1";

const payloadSize = new Trend("payload_size");
const sqlCountTrend = new Trend("sql_count");

export const options = {
  vus: Number(__ENV.VUS) || 10,
  iterations: Number(__ENV.ITERATIONS) || 300,
  summaryTrendStats: ["avg", "min", "med", "max", "p(90)", "p(95)"],
};
export default function () {
    const query = `
    query($instructorId: ID!) {
      instructorCourseSummary(instructorId: $instructorId) {
        instructorId
        courses { id title description }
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
  if (__VU === 1 && __ITER === 0) {
    console.log(`Status=${res.status}`);
    console.log(`Header keys: ${Object.keys(res.headers).join(", ")}`);
  }

  // Robust: Wenn request komplett fehlschlägt (DNS/conn refused), nicht weiter auswerten
  if (!res) return;

  const ok = check(res, {
    "GQL status is 200": (r) => r.status === 200,
    "GQL has no errors": (r) => {
      // GraphQL kann bei HTTP 200 trotzdem errors liefern
      try {
        const b = r.json();
        return !b.errors || b.errors.length === 0;
      } catch (_) {
        return false;
      }
    },
  });

  // Optional: Debug header nur einmal anzeigen
  // if (__ITER === 0) console.log("GQL headers:", JSON.stringify(res.headers));

  // Wenn nicht ok, nicht messen (sonst verfälscht es Trends / payload)
  if (!ok) {
    // hilfreich für Debug
    // console.error(`Non-OK: status=${res.status} body=${res.body}`);
    return;
  }


  // --- SQL Count aus Response-Headern holen (case-insensitive) ---

  const h =
       res.headers["X-Sql-Statements"] ||
       res.headers["X-SQL-Statements"] ||
       res.headers["x-sql-statements"];


  if (h !== undefined) {
    const v = parseInt(Array.isArray(h) ? h[0] : String(h), 10);
    if (!Number.isNaN(v)) {
      sqlCountTrend.add(v);
    }
  }

  // Payload size (safe)
  payloadSize.add((res.body && res.body.length) || 0);
}