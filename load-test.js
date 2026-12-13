import http from 'k6/http';
import { check, sleep } from 'k6';
import encoding from 'k6/encoding';
if (!__ENV.USER1_PASSWORD) throw new Error('Set USER1_PASSWORD');
const auth = 'Basic ' + encoding.b64encode('user1:' + __ENV.USER1_PASSWORD);
export const options = { vus: 100, duration: '1m', summaryTrendStats: ['avg','p(95)','p(99)'], thresholds: { http_req_duration: ['p(95)<300'], http_req_failed: ['rate<0.01'], checks: ['rate==1'] } };
export default function () {
 const res = http.get((__ENV.BASE_URL || 'http://localhost:8081') + '/api/v1/payments?page=0&size=20', {headers:{Authorization:auth}});
 check(res, {'status 200': r => r.status === 200}); sleep(1);
}
