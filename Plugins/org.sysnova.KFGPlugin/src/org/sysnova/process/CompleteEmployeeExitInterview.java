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

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
/**
 *	
 *  @author shyamal @ Sysnova :17-05-18
 */
public class CompleteEmployeeExitInterview extends SvrProcess
{
	/**
	 * 	Prepare
	 */
	protected void prepare ()
	{

	}	//	prepare

	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		String msg="";
		int record_id=getRecord_ID();
		String sql="select totalamt from HR_ExitInterview where HR_ExitInterview_id="+record_id+"";
		BigDecimal totalpoint=DB.getSQLValueBD(get_TrxName(), sql);
		if(totalpoint.compareTo(new BigDecimal(100))==-1)
		{
			//msg="Total Point Must be 100";
			addLog (0, null, null, "Total Point Must be 100");
			return "@Error@";
		}
		String sql1="select IsAgree from HR_ExitInterview where HR_ExitInterview_id="+record_id+"";
		String isAgree=DB.getSQLValueString(get_TrxName(), sql1);
		if(isAgree.equals("N"))
		{
			///msg="Must be select declaration";
			addLog (0, null, null, "Must be select declaration, Agree");
			return "@Error@";
		}
		int updated = DB.executeUpdate("Update HR_ExitInterview set processed='Y' WHERE HR_ExitInterview_id = "+record_id+"");		
		return "Successfully Completed";
	}	//	doIt
}
