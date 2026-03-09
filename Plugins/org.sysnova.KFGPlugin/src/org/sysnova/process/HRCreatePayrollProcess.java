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
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.eevolution.process;
//org.eevolution.process.HRCreatePayrollProcess

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.MBankAccount;
import org.compiere.model.MPayment;
import org.compiere.model.X_AD_Org;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_HR_Period;
import org.eevolution.model.X_HR_Process;
 
/**
 *  Bank Transfer. Generate two Payments entry
 *  
 *  For Bank Transfer From Bank Account "A" 
 *                 
 *	@author victor.perez@e-evoltuion.com
 *	
 **/
public class HRCreatePayrollProcess extends SvrProcess
{
//	private String 		p_DocumentNo= "";				// Document No
//	private String 		p_Description= "";				// Description
//	private int 		p_C_BPartner_ID = 0;   			// Business Partner to be used as bridge
//	private int			p_C_Currency_ID = 0;			// Payment Currency
//	private int 		p_C_ConversionType_ID = 0;		// Payment Conversion Type
//	private int			p_C_Charge_ID = 0;				// Charge to be used as bridge
//
//	private BigDecimal 	p_Amount = new BigDecimal(0);  	// Amount to be transfered between the accounts
//	private int 		p_From_C_BankAccount_ID = 0;	// Bank Account From
//	private int 		p_To_C_BankAccount_ID= 0;		// Bank Account To
//	private Timestamp	p_StatementDate = null;  		// Date Statement
//	private Timestamp	p_DateAcct = null;  			// Date Account
	
	private int 		p_AD_Client_ID = 0;   			// Client
	private int 		p_HR_Period_ID = 0;   			// Payroll Period
	

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
//			if (name.equals("From_C_BankAccount_ID"))
//				p_From_C_BankAccount_ID = para[i].getParameterAsInt();
//			else if (name.equals("To_C_BankAccount_ID"))
//				p_To_C_BankAccount_ID = para[i].getParameterAsInt();
//			else if (name.equals("C_BPartner_ID"))
//				p_C_BPartner_ID = para[i].getParameterAsInt();
//			else if (name.equals("C_Currency_ID"))
//				p_C_Currency_ID = para[i].getParameterAsInt();
//			else if (name.equals("C_ConversionType_ID"))
//				p_C_ConversionType_ID = para[i].getParameterAsInt();
//			else if (name.equals("C_Charge_ID"))
//				p_C_Charge_ID = para[i].getParameterAsInt();
//			else if (name.equals("DocumentNo"))
//				p_DocumentNo = (String)para[i].getParameter();
//			else if (name.equals("Amount"))
//				p_Amount = ((BigDecimal)para[i].getParameter());	
//			else if (name.equals("Description"))
//				p_Description = (String)para[i].getParameter();
//			else if (name.equals("StatementDate"))
//				p_StatementDate = (Timestamp)para[i].getParameter();
//			else if (name.equals("DateAcct"))
//				p_DateAcct = (Timestamp)para[i].getParameter();
//			if (name.equals("AD_Client_ID"))
//				p_AD_Client_ID = para[i].getParameterAsInt();
			if (name.equals("HR_Period_ID"))
				p_HR_Period_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{
		String sql = "SELECT DISTINCT AD_Org_ID FROM HR_Employee WHERE IsActive = 'Y' AND AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID > 0 AND AD_Org_ID NOT IN " +
				" (SELECT AD_Org_ID FROM HR_Process WHERE AD_Client_ID = "+getAD_Client_ID()+" AND HR_Period_ID = "+p_HR_Period_ID+") ORDER BY AD_Org_ID";
		
		int created = 0;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int AD_Org_ID = rs.getInt("AD_Org_ID");
				
				MHRProcess process = new MHRProcess(getCtx(),0,get_TrxName());
				process.setAD_Org_ID(AD_Org_ID);
				
				X_AD_Org org = new X_AD_Org(getCtx(),AD_Org_ID,get_TrxName());
				X_HR_Period period = new X_HR_Period(getCtx(),p_HR_Period_ID,get_TrxName());
				String name =""+org.getName()+"-"+period.getName();
				process.setName(name);
				process.setC_DocType_ID(1000038);
				process.setC_DocTypeTarget_ID(1000038);
				process.setDateAcct(period.getEndDate());
				process.setDocAction(X_HR_Process.DOCACTION_Complete);
				process.setDocStatus(X_HR_Process.DOCSTATUS_Drafted);
				
				sql = "SELECT HR_Payroll_ID  FROM HR_Payroll WHERE IsActive = 'Y' AND AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID = "+AD_Org_ID;
				int HR_Payroll_ID = DB.getSQLValue(get_TrxName(), sql);
				if(HR_Payroll_ID < 1)
					continue;
				
				process.setHR_Payroll_ID(HR_Payroll_ID);
				process.setHR_Period_ID(p_HR_Period_ID);
				///process.setPosted(false);
				process.setProcessing(false);
				process.setIsTest(true);
				process.save();
				created++;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}

			
		//deactivate the process with no employee
		int deactivated = 0;
		sql = "SELECT HR_Process_ID FROM HR_Process p " +
			  " WHERE p.IsActive = 'Y' AND p.AD_Org_ID NOT IN (SELECT DISTINCT AD_Org_ID FROM HR_Employee WHERE AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID > 0)";
		pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int HR_Process_ID = rs.getInt("HR_Process_ID");
				
				X_HR_Process process = new X_HR_Process(getCtx(),HR_Process_ID,get_TrxName());
				process.setIsActive(false);
				process.save();
				deactivated++;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;

		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		
		return "@OK@."+created+" Payroll Process Created. Deactivated = "+deactivated;
	}	//	doIt
		
}	//	ImmediateBankTransfer
