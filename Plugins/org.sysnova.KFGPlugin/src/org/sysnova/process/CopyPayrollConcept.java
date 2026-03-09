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
//org.eevolution.process.CopyPayrollConcept

package org.eevolution.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.logging.Level;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRPayroll;
import org.eevolution.model.MHRPayrollConcept;

import java.sql.ResultSet;

/**
 *	Copy a Payroll to Another Organization's Payroll
 *	
 *  @author Nurul Asad @ Sysnova 
 *  29 May, 2010
 */
public class CopyPayrollConcept extends SvrProcess
{
	public static final String PARAM_SOURCE_HR_Payroll_ID = "HR_Payroll_ID";
	public static final String PARAM_DESTINATION_HR_Payroll_ID = "AD_Org_ID";
	 
	    
	/** Organization Type AD_OrgType_ID */ 
	private int                     m_S_HR_Payroll_ID = 0;
	private int                     m_D_AD_Org_ID = 0;
	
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
            else if (name.equals(PARAM_SOURCE_HR_Payroll_ID))
            { 
                m_S_HR_Payroll_ID = para.getParameterAsInt(); 
            }
            else if (name.equals(PARAM_DESTINATION_HR_Payroll_ID))
            { 
            	m_D_AD_Org_ID = para.getParameterAsInt(); 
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
		if (m_S_HR_Payroll_ID == 0)
			throw new IllegalArgumentException("Source Payroll required");
		if (m_D_AD_Org_ID == 0)
			throw new IllegalArgumentException("Destination Organization required");

		int inserted = 0;
		/**
		 * 
		 */
		String sql = "SELECT HR_Payroll_ID FROM HR_Payroll WHERE AD_Client_ID = "+getAD_Client_ID() +" AND AD_Org_ID = "+m_D_AD_Org_ID;
		int D_HR_Payroll_ID = DB.getSQLValue(get_TrxName(), sql);
		if( D_HR_Payroll_ID < 1)
			return "Error: No Payroll found for this organization. First create a payroll.";
		sql = "SELECT Count(*) FROM HR_PayrollConcept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND HR_Payroll_ID = "+D_HR_Payroll_ID;
		int count = DB.getSQLValue(get_TrxName(), sql);
		if( count > 0)
			return "Error: The Destination Payroll is not empty. For Copy Payroll it must be empty.";
		
		MHRPayroll payroll = new MHRPayroll(getCtx(),D_HR_Payroll_ID,get_TrxName());
		if(!payroll.isActive())
			return "Error: The Destination Payroll is inactive. Activate it first.";
		
		int AD_Org_ID = payroll.getAD_Org_ID();
		sql = "SELECT HR_Concept_ID,Name,SeqNo " +
		  	  " FROM HR_PayrollConcept " +
		 	  " WHERE AD_Client_ID = "+getAD_Client_ID() +
		 	  		" AND HR_Payroll_ID = "+m_S_HR_Payroll_ID  +
			  " ORDER BY SeqNo"; 
				
		int HR_PayrollConcept_ID = 0;
		int HR_Concept_ID = 0;
		
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MHRPayrollConcept pc = new MHRPayrollConcept(getCtx(),0,get_TrxName());
				pc.setAD_Org_ID(AD_Org_ID);
				pc.setHR_Payroll_ID(D_HR_Payroll_ID);
				pc.setName(rs.getString("Name"));
				pc.setHR_Concept_ID(rs.getInt("HR_Concept_ID"));
				
				if(!pc.save())
				{
					
				}
				else
				{
					inserted += 1;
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
		
		return "@OK@: "+inserted+" Payroll Concept(s) copied.";
		
	}	//	doIt
	
	
}	//	CopyPayrollConcept
