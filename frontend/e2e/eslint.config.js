import library from '@commerce/config/eslint/library';

export default [
  ...library,
  {
    // End-to-end tests assert on values they have just checked (a failed assertion fails the test anyway).
    files: ['tests/**/*.ts'],
    rules: { '@typescript-eslint/no-non-null-assertion': 'off' },
  },
];
