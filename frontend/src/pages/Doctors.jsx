import { useEffect, useState } from 'react';
import { doctorsApi } from '../api/client';

export default function Doctors() {
  const [doctors, setDoctors] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    doctorsApi.listAvailable()
      .then((res) => setDoctors(res.data || []))
      .catch((e) => setError(e.message));
  }, []);

  return (
    <div>
      <header className="page-header">
        <h1>Doctors</h1>
        <p>Availability, specializations, and schedules</p>
      </header>
      {error && <p className="error-banner">{error}</p>}
      <div className="table-wrap card">
        <table>
          <thead>
            <tr><th>ID</th><th>Name</th><th>Department</th><th>Specializations</th><th>Fee</th><th>Available</th></tr>
          </thead>
          <tbody>
            {doctors.map((d) => (
              <tr key={d.id}>
                <td>{d.id}</td>
                <td>{d.firstName} {d.lastName}</td>
                <td>{d.department || '—'}</td>
                <td>{(d.specializations || []).join(', ') || '—'}</td>
                <td>${d.consultationFee}</td>
                <td>{d.available ? 'Yes' : 'No'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
