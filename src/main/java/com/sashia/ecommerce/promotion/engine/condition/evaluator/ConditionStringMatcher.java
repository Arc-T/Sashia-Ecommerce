package com.sashia.ecommerce.promotion.engine.condition.evaluator;

import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared operator evaluation helper for string-based promotion conditions.
 */
final class ConditionStringMatcher {

    private ConditionStringMatcher() {
    }

    static boolean matchesAllConditions(java.util.List<Condition> conditions, Set<String> actualTokens) {
        if (actualTokens == null || actualTokens.isEmpty()) {
            return false;
        }
        return conditions.stream().allMatch(condition -> matchesCondition(condition, actualTokens));
    }

    static boolean matchesCondition(Condition condition, Set<String> actualTokens) {
        String raw = condition.getConditionValue();
        if (raw == null || raw.isBlank()) {
            return true;
        }

        Set<String> expectedTokens = Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toUnmodifiableSet());

        if (expectedTokens.isEmpty()) {
            return true;
        }

        ConditionOperatorCode op = condition.getOperator() != null
                ? condition.getOperator().getCode()
                : ConditionOperatorCode.EQ;

        boolean anyMatch = actualTokens.stream().anyMatch(expectedTokens::contains);
        return op == ConditionOperatorCode.NEQ ? !anyMatch : anyMatch;
    }

}
