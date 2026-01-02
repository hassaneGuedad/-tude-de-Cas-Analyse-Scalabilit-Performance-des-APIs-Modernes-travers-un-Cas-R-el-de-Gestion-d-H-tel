import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { ApolloClient, InMemoryCache, gql, useQuery, useMutation } from '@apollo/client';

const client = new ApolloClient({
    uri: 'http://localhost:8082/graphql',
    cache: new InMemoryCache()
});

const ALL_RESERVATIONS_GQL = gql`
  query {
    allReservations {
      id
      client { id nom prenom }
      chambre { id type prix }
      dateDebut
      dateFin
    }
  }
`;

const CREATE_RESERVATION_GQL = gql`
  mutation CreateReservation($reservation: ReservationInput) {
    createReservation(reservation: $reservation) {
      id
    }
  }
`;

function App() {
    const [reservations, setReservations] = useState([]);
    const [protocol, setProtocol] = useState('REST');
    const [formData, setFormData] = useState({
        clientId: '1',
        chambreId: '1',
        dateDebut: '2026-01-10',
        dateFin: '2026-01-15',
        preferences: 'Quiet room'
    });

    const fetchRest = async () => {
        try {
            const res = await axios.get('http://localhost:8082/api/reservations');
            setReservations(res.data);
        } catch (err) {
            console.error(err);
        }
    };

    const { data, loading, refetch } = useQuery(ALL_RESERVATIONS_GQL, {
        client,
        skip: protocol !== 'GraphQL'
    });

    const [createGql] = useMutation(CREATE_RESERVATION_GQL, { client });

    useEffect(() => {
        if (protocol === 'REST') {
            fetchRest();
        } else if (protocol === 'GraphQL' && data) {
            setReservations(data.allReservations);
        }
    }, [protocol, data]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (protocol === 'REST') {
            await axios.post('http://localhost:8082/api/reservations', {
                client: { id: parseInt(formData.clientId) },
                chambre: { id: parseInt(formData.chambreId) },
                dateDebut: formData.dateDebut,
                dateFin: formData.dateFin,
                preferences: formData.preferences
            });
            fetchRest();
        } else {
            await createGql({ variables: { reservation: formData } });
            refetch();
        }
    };

    return (
        <div style={{ padding: '40px', fontFamily: 'Segoe UI, sans-serif', maxWidth: '1000px', margin: 'auto' }}>
            <h1 style={{ textAlign: 'center', color: '#333' }}>Hotel Reservation API Comparison Study</h1>

            <div style={{ display: 'flex', justifyContent: 'center', gap: '10px', marginBottom: '30px' }}>
                {['REST', 'GraphQL', 'SOAP', 'gRPC'].map(p => (
                    <button
                        key={p}
                        onClick={() => setProtocol(p)}
                        disabled={p === 'SOAP' || p === 'gRPC'}
                        style={{
                            padding: '10px 20px',
                            cursor: (p === 'REST' || p === 'GraphQL') ? 'pointer' : 'not-allowed',
                            backgroundColor: protocol === p ? '#007bff' : '#f8f9fa',
                            color: protocol === p ? 'white' : '#333',
                            border: '1px solid #ddd',
                            borderRadius: '5px'
                        }}
                    >
                        {p}
                    </button>
                ))}
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '20px' }}>
                <div style={{ background: '#fff', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 10px rgba(0,0,0,0.1)' }}>
                    <h3>Create Reservation ({protocol})</h3>
                    <form onSubmit={handleSubmit}>
                        <div style={{ marginBottom: '10px' }}>
                            <label>Client ID: </label>
                            <input type="text" value={formData.clientId} onChange={e => setFormData({ ...formData, clientId: e.target.value })} style={{ width: '100%' }} />
                        </div>
                        <div style={{ marginBottom: '10px' }}>
                            <label>Chambre ID: </label>
                            <input type="text" value={formData.chambreId} onChange={e => setFormData({ ...formData, chambreId: e.target.value })} style={{ width: '100%' }} />
                        </div>
                        <div style={{ marginBottom: '10px' }}>
                            <label>Date Début: </label>
                            <input type="date" value={formData.dateDebut} onChange={e => setFormData({ ...formData, dateDebut: e.target.value })} style={{ width: '100%' }} />
                        </div>
                        <div style={{ marginBottom: '10px' }}>
                            <label>Date Fin: </label>
                            <input type="date" value={formData.dateFin} onChange={e => setFormData({ ...formData, dateFin: e.target.value })} style={{ width: '100%' }} />
                        </div>
                        <div style={{ marginBottom: '10px' }}>
                            <label>Préférences: </label>
                            <input type="text" value={formData.preferences} onChange={e => setFormData({ ...formData, preferences: e.target.value })} style={{ width: '100%' }} />
                        </div>
                        <button type="submit" style={{ width: '100%', padding: '10px', backgroundColor: '#28a745', color: 'white', border: 'none', borderRadius: '5px' }}>Reserve Now</button>
                    </form>
                </div>

                <div style={{ background: '#fff', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 10px rgba(0,0,0,0.1)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <h3>Reservations List</h3>
                        <button onClick={() => protocol === 'REST' ? fetchRest() : refetch()} style={{ padding: '5px 10px' }}>Refresh</button>
                    </div>
                    {loading && <p>Loading...</p>}
                    <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: '10px' }}>
                        <thead>
                            <tr style={{ background: '#f4f4f4' }}>
                                <th style={{ border: '1px solid #ddd', padding: '8px' }}>ID</th>
                                <th style={{ border: '1px solid #ddd', padding: '8px' }}>Client</th>
                                <th style={{ border: '1px solid #ddd', padding: '8px' }}>Room</th>
                                <th style={{ border: '1px solid #ddd', padding: '8px' }}>Dates</th>
                            </tr>
                        </thead>
                        <tbody>
                            {reservations.map(res => (
                                <tr key={res.id}>
                                    <td style={{ border: '1px solid #ddd', padding: '8px' }}>{res.id}</td>
                                    <td style={{ border: '1px solid #ddd', padding: '8px' }}>{res.client?.nom} {res.client?.prenom}</td>
                                    <td style={{ border: '1px solid #ddd', padding: '8px' }}>{res.chambre?.type}</td>
                                    <td style={{ border: '1px solid #ddd', padding: '8px', fontSize: '12px' }}>{res.dateDebut} to {res.dateFin}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}

export default App;
