// Flat ESLint configuration for the Next.js applications.
import nextCoreWebVitals from 'eslint-config-next/core-web-vitals';
import nextTypescript from 'eslint-config-next/typescript';
import jsxA11y from 'eslint-plugin-jsx-a11y';

export default [
  { ignores: ['.next/**', 'next-env.d.ts', 'coverage/**'] },
  ...nextCoreWebVitals,
  ...nextTypescript,
  {
    rules: {
      ...jsxA11y.flatConfigs.strict.rules,
      '@typescript-eslint/consistent-type-imports': 'error',
      'no-restricted-globals': [
        'error',
        {
          name: 'localStorage',
          message: 'Do not store data in browser storage (SECURITY_ARCHITECTURE.md).',
        },
        {
          name: 'sessionStorage',
          message: 'Do not store data in browser storage (SECURITY_ARCHITECTURE.md).',
        },
      ],
    },
  },
];
