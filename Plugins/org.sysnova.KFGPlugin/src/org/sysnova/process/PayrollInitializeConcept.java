package org.eevolution.process; 
//org.eevolution.process.PayrollInitializeConcept

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level; 
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.eevolution.model.MHRProcess; 
import org.eevolution.model.X_HR_Process;
 	

public class PayrollInitializeConcept extends SvrProcess 
{ 
    public static final String PARAM_HR_Period_ID = "HR_Period_ID";
    public static final String PARAM_Reset_Attribute_Payroll = "Reset_Payroll";
    public static final String PARAM_Reset_Attribute_Organization = "Reset_Organization";
    public static final String PARAM_Reset_2005_Others_Deduction = "Reset_Concept_2005_Others(-)";
    public static final String PARAM_Reset_2006_Adjustment_Addition = "Reset_Concept_2006_Adjustment(+)";
    public static final String PARAM_Reset_2007_ArrearDue_Addition = "Reset_Concept_2007_ArrearDue";
    public static final String PARAM_Deactivate_Invalid_Attribute = "Deactivate_Invalid_Attribute";
// 	public static final String PARAM_IsTest = "IsTest";

    /** Payroll Process */ 
    private int                     m_HR_Period_ID;
    private String 				m_Reset_Payroll;
    private String 				m_Reset_Organization;
    private String 				m_Reset_Concept_2005_Others;
    private String 				m_Reset_Concept_2006_Adjustment;
    private String 				m_Reset_Concept_2007_ArrearDue;
    private String 				m_Deactivate_Invalid_Attribute;
     
    @Override 
    protected void prepare() 
    { 
        for (ProcessInfoParameter para : getParameter()) 
        { 
            String name = para.getParameterName(); 
            if (para.getParameter() == null) 
            { 
               log.fine("Null Parameter: " + name); 
            } 
	        else if (name.equals(PARAM_Reset_Attribute_Payroll)) 
	        { 
	          m_Reset_Payroll = para.getParameter().toString(); 
	        }
	        else if (name.equals(PARAM_Reset_Attribute_Organization)) 
	        { 
	        	m_Reset_Organization = para.getParameter().toString(); 
	        }
	        else if (name.equals(PARAM_Reset_2005_Others_Deduction)) 
	        { 
	        	m_Reset_Concept_2005_Others = para.getParameter().toString(); 
	        }
	        else if (name.equals(PARAM_Reset_2006_Adjustment_Addition)) 
	        { 
	        	m_Reset_Concept_2006_Adjustment = para.getParameter().toString(); 
	        }
	        else if (name.equals(PARAM_Reset_2007_ArrearDue_Addition)) 
	        { 
	        	m_Reset_Concept_2007_ArrearDue = para.getParameter().toString(); 
	        }
	        else if (name.equals(PARAM_Deactivate_Invalid_Attribute)) 
	        { 
	        	m_Deactivate_Invalid_Attribute = para.getParameter().toString(); 
	        }
            else 
            { 
               log.log(Level.SEVERE, "Unknown Parameter: " + name); 
            } 
        } 
    } 
     
    @Override 
    protected String doIt() throws Exception 
    { 
            /**
             * Asad @ Sysnova
             * 10 May, 2010
             * Initialize selected concepts
             */
   		 return "@Processed@: Use reports and manual update instead.";
    } 
}
