package org.d71.jrulexpr.function;

import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.AbstractFunction;
import com.ezylang.evalex.functions.FunctionParameter;
import com.ezylang.evalex.parser.Token;
import org.d71.jrulexpr.rule.RuleTrigger;
import org.openhab.automation.jrule.things.JRuleAbstractThing;
import org.openhab.automation.jrule.things.JRuleThingRegistry;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@FunctionParameter(name = "thing")
public class Thing extends AbstractFunction implements JrxFunction<String> {
    private String thing;

    @Override
    public String getToken() {
        return "THING";
    }

    @Override
    public void setParameters(List<Object> values) {
        if (values.size() == 1) {
            thing = (String) values.get(0);
        }
    }

    @Override
    public Set<RuleTrigger> getRuleTriggers() {
        record TriggerRecord(String getThing) implements RuleTrigger {}

        return thing == null ? Collections.emptySet() : Collections.singleton(new TriggerRecord(thing));
    }

    @Override
    public String getValue(Object... parameters) {
        String rv = null;
        if (parameters.length == 1) {
            JRuleAbstractThing thingObj = JRuleThingRegistry.get((String)parameters[0], JRuleAbstractThing.class);
            if (thingObj != null)
                rv = thingObj.getStatus().toString();
        }
        return rv;
    }

    @Override
    public EvaluationValue evaluate(Expression expression, Token functionToken, EvaluationValue... parameterValues) throws EvaluationException {
        String val = parameterValues.length == 1 ? getValue(parameterValues[0].getStringValue()) : null;
        return val == null ? EvaluationValue.NULL_VALUE : EvaluationValue.stringValue(val);
    }
}
