module.exports = {
  root: true,
  env: { es2022: true },
  extends: ['airbnb-base', 'plugin:@typescript-eslint/recommended'],
  parser: '@typescript-eslint/parser',
  parserOptions: { ecmaVersion: 'latest', sourceType: 'module' },
  rules: { 'import/no-unresolved': 'off', 'no-console': 'off' },
};