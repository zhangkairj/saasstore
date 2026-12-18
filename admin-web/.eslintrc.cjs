module.exports = {
  root: true,
  env: { browser: true, es2022: true },
  extends: [
    'airbnb-base',
    'plugin:vue/vue3-recommended',
    'plugin:@typescript-eslint/recommended',
  ],
  parser: 'vue-eslint-parser',
  parserOptions: {
    parser: '@typescript-eslint/parser',
    ecmaVersion: 'latest',
    sourceType: 'module',
  },
  settings: {
    'import/resolver': { typescript: true },
  },
  rules: {
    'import/no-unresolved': 'off',
    'no-console': 'warn',
  },
};