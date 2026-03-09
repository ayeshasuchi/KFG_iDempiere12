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

import java.util.Map;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.process.matchAllocation;
import org.compiere.util.DB;
//##################### Start: T20 ##################
/*
 * unused packages
import org.eevolution.model.MHRAttendance;
import org.compiere.util.Env;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_HR_Period;
import org.eevolution.model.X_HR_Process;
import org.compiere.util.AdempiereUserError;
import org.compiere.model.MBankAccount;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MPayment;
import org.compiere.model.X_AD_Org;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
 * */

//##################### End: T20 ####################

 
/**
 *  Bank Transfer. Generate two Payments entry
 *  
 *  For Bank Transfer From Bank Account "A" 
 *                 
 *	@author victor.perez@e-evoltuion.com
 *	
 **/
public class InterIntraTestProcess extends SvrProcess
{

	private int 		p_allocation_id = 0;   			// Client
	private int 		m_allocation_id = 0;   
	

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("AllocationID"))
				p_allocation_id = para[i].getParameterAsInt();
			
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
		matchAllocation auto=new matchAllocation();
	Map invMap=	auto.matchPayment(p_allocation_id);

		
		return ""+invMap;
	}	//	doIt
	
	

    boolean isInter=true;
    String sql="";
    
    public boolean calculateIntercompany(int p_Org_ID1,int p_Org_ID2)
     {
    	 sql ="select find_interintra("+p_Org_ID1+","+p_Org_ID2+") ";
    	 int count = DB.getSQLValue(get_TrxName(), sql);
    	 if(count==0) isInter=true;
    	 else if(count>0) isInter=false;
   	return isInter;
}
}//	ImmediateBankTransfer
