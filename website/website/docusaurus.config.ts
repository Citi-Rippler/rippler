import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';

// This runs in Node.js - Don't use client-side code here (browser APIs, JSX...)

const config: Config = {
  title: 'Rippler',
  tagline: 'Ripple Impact Prediction and Propagation Logging for Engineering Resilience',
  favicon: 'img/favicon.svg',

  // Future flags, see https://docusaurus.io/docs/api/docusaurus-config#future
  future: {
    v4: true, // Improve compatibility with the upcoming Docusaurus v4
  },

  // Set the production url of your site here
  url: 'https://rippler-docs.hanisntsolo.dev',
  // Set the /<baseUrl>/ pathname under which your site is served
  // For GitHub pages deployment, it is often '/<projectName>/'
  baseUrl: '/',

  // GitHub pages deployment config.
  // If you aren't using GitHub pages, you don't need these.
  organizationName: 'hanisntsolo', // Usually your GitHub org/user name.
  projectName: 'rippler', // Usually your repo name.

  onBrokenLinks: 'warn',
  onBrokenMarkdownLinks: 'warn',

  // Even if you don't use internationalization, you can use this field to set
  // useful metadata like html lang. For example, if your site is Chinese, you
  // may want to replace "en" with "zh-Hans".
  i18n: {
    defaultLocale: 'en',
    locales: ['en'],
  },

  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.ts',
          // Please change this to your repo.
          // Remove this to remove the "edit this page" links.
          editUrl:
            'https://github.com/Citi-Rippler/rippler/tree/main/website/',
        },
        blog: false, // Disable blog plugin
        theme: {
          customCss: './src/css/custom.css',
        },
      } satisfies Preset.Options,
    ],
  ],

  themeConfig: {
    // Replace with your project's social card
    image: 'img/rippler-social-card.svg',
    colorMode: {
      respectPrefersColorScheme: true,
    },
    navbar: {
      title: 'Rippler',
      logo: {
        alt: 'Rippler Logo',
        src: 'img/thunderbolt-logo.svg',
      },
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'tutorialSidebar',
          position: 'left',
          label: 'Docs',
        },
        {
          to: '/docs/architecture',
          label: 'Architecture',
          position: 'left',
        },
        {
          to: '/docs/services/launchpad',
          label: 'Launchpad',
          position: 'left',
        },
        {
          to: '/docs/services/llm-service',
          label: 'LLM Service',
          position: 'left',
        },
        {
          to: '/docs/services/dependency-graph',
          label: 'Dependency Graph',
          position: 'left',
        },
        {
          to: '/docs/services/api-gateway',
          label: 'API Gateway',
          position: 'left',
        },
        {
          to: '/docs/services/rippler-ui',
          label: 'Rippler UI',
          position: 'left',
        },
        {
          to: '/docs/services/auth-service',
          label: 'Auth Service',
          position: 'left',
        },
        {
          to: '/docs/services/audit-service',
          label: 'Audit Service',
          position: 'left',
        },
        {
          to: '/docs/services/logger-service',
          label: 'Logger Service',
          position: 'left',
        },
        {
          href: 'https://github.com/Citi-Rippler/rippler',
          label: 'GitHub',
          position: 'right',
        },
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Docs',
          items: [
            {
              label: 'Getting Started',
              to: '/docs/intro',
            },
            {
              label: 'Architecture',
              to: '/docs/architecture',
            },
          ],
        },
        {
          title: 'Community',
          items: [
            {
              label: 'GitHub',
              href: 'https://github.com/Citi-Rippler/rippler',
            },
          ],
        },
        {
          title: 'More',
          items: [
            {
              label: 'Contribution Guide',
              to: '/docs/contribution-guide',
            },
          ],
        },
      ],
      copyright: `Copyright © ${new Date().getFullYear()} Rippler. Built with Docusaurus.`,
    },
    prism: {
      theme: prismThemes.github,
      darkTheme: prismThemes.dracula,
    },
  } satisfies Preset.ThemeConfig,
};

export default config;
