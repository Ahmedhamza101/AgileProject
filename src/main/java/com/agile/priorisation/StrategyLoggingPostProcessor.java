package com.agile.priorisation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

// Cycle de vie des beans : appelé par Spring après l'initialisation de chaque bean ;
// journalise les stratégies de priorisation enregistrées au démarrage.
@Slf4j
@Component
public class StrategyLoggingPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof PrioritizationStrategy s) {
            log.info("Stratégie de priorisation enregistrée : {} ({})", s.technique(), beanName);
        }
        return bean;
    }
}
