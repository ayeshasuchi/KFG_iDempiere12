package org.sysnova.factories;

import org.adempiere.base.IProcessFactory;
import org.compiere.process.ProcessCall;

public class ProcessFactory implements IProcessFactory {

    @Override
    public ProcessCall newProcessInstance(String className) {
        try {
            Class<?> clazz = Class.forName(className);

            if (ProcessCall.class.isAssignableFrom(clazz)) {
                return (ProcessCall) clazz.getConstructor().newInstance();
            }

        } catch (Exception e) {
            // optional: log error
            e.printStackTrace();
        }

        return null;
    }
}
