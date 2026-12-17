/**
 * Configuration centralisée des URLs.
 *
 * `apiBaseUrl` est une URL relative : le serveur de développement Angular la proxie
 * vers agent-client (voir proxy.conf.json). Ainsi le navigateur reste en same-origin
 * et aucun CORS n'est nécessaire côté Spring Boot.
 *
 * Les URL MCP sont documentées uniquement : le frontend ne les appelle jamais.
 */
export const environment = {
  production: false,
  apiBaseUrl: '/api',
  chatPath: '/chat',
  agentBaseUrl: 'http://localhost:8081',
  mcpDataUrl: 'http://localhost:9090/mcp',
  mcpRagUrl: 'http://localhost:9091/mcp',
};
