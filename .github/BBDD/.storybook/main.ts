import type { StorybookConfig } from '@storybook/react';

const config: StorybookConfig = {
  stories: ['../frontend/src/ui/**/*.stories.@(ts|tsx)'],
  addons: [
    '@storybook/addon-essentials',
    '@storybook/addon-a11y'
  ],
  framework: {
    name: '@storybook/react-vite',
    options: {}
  },
};
export default config;