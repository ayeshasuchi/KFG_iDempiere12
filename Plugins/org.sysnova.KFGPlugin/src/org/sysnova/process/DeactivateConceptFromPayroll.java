/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * Copyright (C) 2003-2008 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Oscar Gómez  www.e-evolution.com                           *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
//package org.eevolution.process;
//org.eevolution.process.DeactivateConceptFromPayroll

package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.logging.Level;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRPayrollConcept;

import java.sql.ResultSet;

/**
 *	Deactivate selected concept from selected or all payroll
 *	
 *  @author Nurul Asad @ Sysnova 
 *  27 May, 2010
 */
public class DeactivateConceptFromPayroll extends SvrProcess
{
	public static final String PARAM_HR_Concept_ID = "HR_Concept_ID";
	public static final String PARAM_AD_OrgType_ID = "AD_OrgType_ID"; 
	    
	/** Organization Type AD_OrgType_ID */ 
    private int                     m_AD_OrgType_ID = 0;
    private int                     m_HR_Concept_ID = 0;
	/**
	 * 	Prepare
	 */
	protected void prepare ()
	{
	    for (ProcessInfoParameter para : getParameter()) 
        { 
            String name = para.getParameterName(); 
            if (para.getParameter() == null) 
            { 
                log.fine("Null Parameter: " + name); 
            }
            else if (name.equals(PARAM_HR_Concept_ID))
            { 
                m_HR_Concept_ID = para.getParameterAsInt(); 
            }
            else if (name.equals(PARAM_AD_OrgType_ID))
            { 
                m_AD_OrgType_ID = para.getParameterAsInt(); 
            }
            else 
            { 
                log.log(Level.SEVERE, "Unknown Parameter: " + name); 
            } 
        }  
	}	//	prepare

	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	protected String doIt ()
		throws Exception
	{
		if (m_HR_Concept_ID == 0)
			throw new IllegalArgumentException("Payroll Concept required");

		int deactivated = 0;
		/**
		 * First select the distinct payroll according to the user criteria.
		 * And just deactivate them
		 */
		String sql = "SELECT pc.HR_PayrollConcept_ID " +
				" FROM " +
				" HR_Payroll pr " +
				" JOIN AD_Org org ON (pr.AD_Org_ID = org.AD_Org_ID) " +
				" LEFT JOIN AD_Orginfo oinfo ON (oinfo.AD_Org_ID = org.AD_Org_ID) " +
				" LEFT JOIN AD_OrgType otype ON (oinfo.AD_OrgType_ID = otype.AD_OrgType_ID) " +
				" JOIN HR_PayrollConcept pc ON (pr.HR_Payroll_ID = pc.HR_Payroll_ID) " +
				" WHERE pr.AD_Client_ID = "+getAD_Client_ID() +" AND pr.AD_org_ID > 0 " +
						" AND pr.IsActive = 'Y' " +
						" AND pc.IsActive = 'Y' " +
						" AND pc.HR_Concept_ID = "+m_HR_Concept_ID;
		if(m_AD_OrgType_ID > 0)
			sql += " AND otype.AD_OrgType_ID = "+m_AD_OrgType_ID;
						
		
		int HR_PayrollConcept_ID = 0;
		
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				HR_PayrollConcept_ID = rs.getInt("HR_PayrollConcept_ID");
			
				MHRPayrollConcept pc = new MHRPayrollConcept(getCtx(),HR_PayrollConcept_ID,get_TrxName());
				pc.setIsActive(false);
				if(!pc.save())
				{
					
				}
				else
				{
					deactivated += 1;
				}

			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		
		return "@OK@: Deactivated = "+deactivated;
		
	}	//	doIt
	
}	//	DeactivateConceptFromPayroll
