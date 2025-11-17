import type {ReactNode} from 'react';
import clsx from 'clsx';
import Heading from '@theme/Heading';
import styles from './styles.module.css';

type FeatureItem = {
  title: string;
  Svg: React.ComponentType<React.ComponentProps<'svg'>>;
  description: ReactNode;
};

const FeatureList: FeatureItem[] = [
  {
    title: 'Automated Impact Analysis',
    Svg: require('@site/static/img/feature-analysis.svg').default,
    description: (
      <>
        Rippler automatically analyzes PR changes and predicts downstream impacts
        across your microservice architecture, helping teams understand the ripple
        effects of code changes.
      </>
    ),
  },
  {
    title: 'LLM-Powered Insights',
    Svg: require('@site/static/img/feature-llm.svg').default,
    description: (
      <>
        Leverages advanced language models to provide context-aware impact predictions
        and intelligent dependency detection across your services.
      </>
    ),
  },
  {
    title: 'Seamless Integration',
    Svg: require('@site/static/img/feature-integration.svg').default,
    description: (
      <>
        Integrates directly with GitHub workflows and supports submodule-based
        architectures. Get notified when your changes affect other services.
      </>
    ),
  },
];

function Feature({title, Svg, description}: FeatureItem) {
  return (
    <div className={clsx('col col--4')}>
      <div className="text--center">
        <Svg className={styles.featureSvg} role="img" />
      </div>
      <div className="text--center padding-horiz--md">
        <Heading as="h3">{title}</Heading>
        <p>{description}</p>
      </div>
    </div>
  );
}

export default function HomepageFeatures(): ReactNode {
  return (
    <section className={styles.features}>
      <div className="container">
        <div className="row">
          {FeatureList.map((props, idx) => (
            <Feature key={idx} {...props} />
          ))}
        </div>
      </div>
    </section>
  );
}
