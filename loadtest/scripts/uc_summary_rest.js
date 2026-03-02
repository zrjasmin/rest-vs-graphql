import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://ba-api-standard:8080";
const INSTRUCTOR_ID = __ENV.INSTRUCTOR_ID || "1";

const payloadSize = new Trend('payload_size');
const sqlCountTrend = new Trend("sql_count");

export const options = {
  vus: Number(__ENV.VUS) || 10,
  iterations: Number(__ENV.ITERATIONS) || 300,
  summaryTrendStats: ["avg", "min", "med", "max", "p(90)", "p(95)"],
};

export default function () {
  const query = `
  query($instructorId: ID!) {
    courseSummaryOptimized(instructorId: $instructorId) {
      instructorId
      courses { id title description }
      enrollmentCountsByCourse { courseId count }
      statusCountsByCourse { courseId statusCount { active completed } }
      assignmentCountsByCourse { courseId count }
      submissionCountsByCourse { courseId count }
    }
  }
`;

export default function () {
  const url = `${BASE_URL}/api/instructors/${INSTRUCTOR_ID}/courses/summary`;

  const res = http.get(url, {

    tags: { api: "REST", uc: "CourseSummary" },
  });

  check(res, {
    "REST status is 2xx": (r) => r.status >= 200 && r.status < 300,
  });

  let h;
  for (const k of Object.keys(res.headers)) {
    if (k.toLowerCase() === "x-sql-statements") {
      h = res.headers[k];
      break;
    }
  }

  if (h !== undefined) {
    const v = parseInt(Array.isArray(h) ? h[0] : h, 10);
    if (!Number.isNaN(v)) {
      sqlCountTrend.add(v);
    }
  }

  payloadSize.add(res.body.length);

}