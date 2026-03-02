import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://api-optimized-graphql:8080";
const STUDENT_ID = __ENV.STUDENT_ID || "28";
const COURSE_ID = __ENV.COURSE_ID || "1";

const payloadSize = new Trend("payload_size");
const sqlCountTrend = new Trend("sql_count");

export const options = {
  vus: Number(__ENV.VUS) || 10,
  iterations: Number(__ENV.ITERATIONS) || 300,
  summaryTrendStats: ["avg", "min", "med", "max", "p(90)", "p(95)"],
};


export default function () {
  const query = `
    query($studentId: ID!, $courseId: ID!) {
      courseOverviewOptimized(studentId: $studentId, courseId: $courseId) {
        course { id title description }
        enrollmentStatus
        progress { submitted total progress }
        lessons { id title }
        assignmentCountsByLesson { lessonId count }
      }
    }
  `;

 const payload = JSON.stringify({
  query,
  variables: { studentId: STUDENT_ID, courseId: COURSE_ID },
});


  const res = http.post(`${BASE_URL}/graphql`, payload, {
    headers: { "Content-Type": "application/json" },
    tags: { api: "GraphQL", uc: "CourseOverview" },
  });

  if (!res) return;

  const ok = check(res, {
    "GQL status is 200": (r) => r.status === 200,
    "GQL has no errors": (r) => {
      try {
        const b = r.json();
        return !b.errors || b.errors.length === 0;
      } catch (_) {
        return false;
      }
    },
  });

  if (!ok) return;

  // SQL Count Header (case-insensitive)
  let h;
  for (const k of Object.keys(res.headers)) {
    if (k.toLowerCase() === "x-sql-statements") {
      h = res.headers[k];
      break;
    }
  }

  if (h !== undefined) {
    const v = parseInt(Array.isArray(h) ? h[0] : String(h), 10);
    if (!Number.isNaN(v)) sqlCountTrend.add(v);
  }

  payloadSize.add((res.body && res.body.length) || 0);
}