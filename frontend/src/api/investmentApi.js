const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

function authHeaders() {
  const token = localStorage.getItem('token');
  const headers = { 'Content-Type': 'application/json' };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

async function handleResponse(response) {
  if (response.status === 401) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.reload();
    throw new Error('Sessão expirada. Faça login novamente.');
  }
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || `Erro ${response.status}`);
  }
  return response.status === 204 ? null : response.json();
}

export async function fetchInvestments(type) {
  const url = type
    ? `${API_URL}/investments?type=${type}`
    : `${API_URL}/investments`;
  const response = await fetch(url, { headers: authHeaders() });
  return handleResponse(response);
}

export async function fetchInvestmentById(id) {
  const response = await fetch(`${API_URL}/investments/${id}`, { headers: authHeaders() });
  return handleResponse(response);
}

export async function createInvestment(data) {
  const response = await fetch(`${API_URL}/investments`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(response);
}

export async function updateInvestment(id, data) {
  const response = await fetch(`${API_URL}/investments/${id}`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify(data),
  });
  return handleResponse(response);
}

export async function updateMarketPrice(id, currentMarketPrice) {
  const response = await fetch(`${API_URL}/investments/${id}/market-price`, {
    method: 'PATCH',
    headers: authHeaders(),
    body: JSON.stringify({ currentMarketPrice }),
  });
  return handleResponse(response);
}

export async function deleteInvestment(id) {
  const response = await fetch(`${API_URL}/investments/${id}`, {
    method: 'DELETE',
    headers: authHeaders(),
  });
  return handleResponse(response);
}

export async function fetchSummary() {
  const response = await fetch(`${API_URL}/investments/summary`, { headers: authHeaders() });
  return handleResponse(response);
}

// Simulation endpoints (public, no auth needed)
export async function startSimulation() {
  const response = await fetch(`${API_URL}/simulation/start`, { method: 'POST' });
  return handleResponse(response);
}

export async function stopSimulation() {
  const response = await fetch(`${API_URL}/simulation/stop`, { method: 'POST' });
  return handleResponse(response);
}

export async function getSimulationStatus() {
  const response = await fetch(`${API_URL}/simulation/status`);
  return handleResponse(response);
}
