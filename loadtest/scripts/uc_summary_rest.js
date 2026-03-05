import http from "k6/http";
import { check } from "k6";
import { Trend } from "k6/metrics";

const BASE_URL = __ENV.BASE_URL || "http://ba-api-standard:8080";
const INSTRUCTOR_ID = __ENV.INSTRUCTOR_ID || "1";

const payloadSize = new Trend("payload_size");
const sqlCountTrend = new Trend("sql_count");

export const options = {
  vus: Number(__ENV.VUS) || 10,
  iterations: Number(__ENV.ITERATIONS) || 300,
  summaryTrendStats: ["avg", "min", "med", "max", "p(90)", "p(95)"],
};

export default function () {
  const url = `${BASE_URL}/api/instructors/${INSTRUCTOR_ID}/courses/summary`;

  const res = http.get(url, {
    tags: { api: "REST", uc: "CourseSummary" },
  });

  if (__VU === 1 && __ITER === 0) {
    console.log(`Header keys: ${Object.keys(res.headers).join(", ")}`);
    console.log(`Raw header x-sql-statements: ${res.headers["x-sql-statements"]}`);
    console.log(`Raw header X-SQL-Statements: ${res.headers["X-SQL-Statements"]}`);
  }

  check(res, {
    "REST status is 2xx": (r) => r.status >= 200 && r.status < 300,
  });
//  check(res, {
//    "SQL header present": (r) => !!r.headers["X-SQL-Statements"],
//  });

  // Header auslesen (robust, case-insensitive)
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





  payloadSize.add(res.body.length);
}