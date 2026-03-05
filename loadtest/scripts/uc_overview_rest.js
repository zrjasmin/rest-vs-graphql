import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://ba-api-standard:8080";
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
  const url = `${BASE_URL}/api/students/${STUDENT_ID}/courses/${COURSE_ID}/details`;

  const res = http.get(url, {
    tags: { api: "REST", uc: "CourseOverview" }, // oder "CourseDetails"
  });

  const ok = check(res, {
    "REST status is 2xx": (r) => r.status >= 200 && r.status < 300,
  });

  check(res, {
    "SQL header present": (r) => !!res.headers["X-Sql-Statements"],
  });

  // Wenn nicht ok, keine Metriken adden (sonst verfälscht es payload/sql)
  if (!ok) return;

  // --- SQL Count aus Header lesen (case-insensitive) ---
  const sqlH =
       res.headers["X-Sql-Statements"] ||
       res.headers["X-SQL-Statements"] ||
       res.headers["x-sql-statements"];



     if (sqlH) {
       const v = parseInt(String(sqlH).trim(), 10);
       if (!Number.isNaN(v)) sqlCountTrend.add(v);
     } else {
       console.log(`Missing SQL header for ${res.url} status=${res.status}`);

     }

  // payload size (safe)
  payloadSize.add((res.body && res.body.length) || 0);
}