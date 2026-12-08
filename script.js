import http from 'k6/http';
import { sleep, check } from 'k6';

export const options = {
    batchPerHost: 10,
    scenarios: {
        article_view_scenario: {
            //name
            executor: 'shared-iterations',

            // scenario configuration
            startTime: "10s",
            vus: 100,
            iterations: 2000,
            maxDuration: "10s",

        },

    },

};

export default function() {
  const res = http.get('http://localhost:8080/playlist/all');
  check(res, { "status is 200": (res) => res.status === 200 });
  sleep(1);
}
