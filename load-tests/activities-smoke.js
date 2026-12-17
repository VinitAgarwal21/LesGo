import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: 100,
  duration: '120s',
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<750'],
  },
};

const baseUrl = __ENV.BASE_URL || 'http://localhost';

export default function () {
  const response = http.get(`${baseUrl}/api/events`);
  check(response, {
    'activity feed responds successfully': (result) => result.status === 200,
    'activity feed returns JSON': (result) => result.headers['Content-Type']?.includes('application/json'),
  });
  sleep(1);
}