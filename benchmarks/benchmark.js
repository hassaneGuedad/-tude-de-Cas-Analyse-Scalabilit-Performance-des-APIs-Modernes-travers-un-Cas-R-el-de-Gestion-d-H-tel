import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '1m', target: 100 },
        { duration: '1m', target: 500 },
        { duration: '30s', target: 0 },
    ],
};

const BASE_URL = 'http://localhost:8082';

export default function () {
    // Test REST
    let resRest = http.get(`${BASE_URL}/api/reservations`);
    check(resRest, { 'REST status is 200': (r) => r.status === 200 });

    // Test GraphQL
    let query = `query { allReservations { id client { nom } } }`;
    let resGql = http.post(`${BASE_URL}/graphql`, JSON.stringify({ query: query }), {
        headers: { 'Content-Type': 'application/json' },
    });
    check(resGql, { 'GraphQL status is 200': (r) => r.status === 200 });

    // Test SOAP (approximate)
    let soapMsg = `
    <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ws="http://com.hotel/ws">
       <soapenv:Header/>
       <soapenv:Body>
          <ws:getReservationRequest>
             <ws:id>1</ws:id>
          </ws:getReservationRequest>
       </soapenv:Body>
    </soapenv:Envelope>`;
    let resSoap = http.post(`${BASE_URL}/ws`, soapMsg, {
        headers: { 'Content-Type': 'text/xml' },
    });
    check(resSoap, { 'SOAP status is 200': (r) => r.status === 200 });

    sleep(1);
}
