// Change only API_ENV when switching between local, test, and production.
const API_ENV = 'development'

const API_URLS = {
  development: 'http://localhost:8080',
  test: 'https://test-api.example.com',
  production: 'https://api.example.com'
}

module.exports = {
  API_ENV,
  API_BASE_URL: API_URLS[API_ENV]
}
