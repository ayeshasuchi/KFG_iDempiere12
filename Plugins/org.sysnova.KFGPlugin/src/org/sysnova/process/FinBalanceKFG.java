/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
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
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.process;

import java.math.*;
import java.util.*;

import org.compiere.model.*;
import org.compiere.process.*;
import java.util.logging.*;
import org.compiere.util.*;

/**
 *  Financial Balance Maintenance Engine
 *
 *  @author Jorg Janke
 *  @version $Id: FinBalanceKFG.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 *  @author Low Heng Sin
 *  - Make always delete + insert to resolved Feature Request [ 1557707 ] and
 *    bug [1619917]
 */
public class FinBalanceKFG extends SvrProcess
{
	/**
	 * 	Financial Report Constructor
	 */
	public FinBalanceKFG()
	{
		super();
		log.info(" ");
	}	//	FinBalanceKFG

	/**	Logger							*/
	protected static CLogger		s_log = CLogger.getCLogger (FinBalanceKFG.class);

	private int			p_C_AcctSchema_ID = 0;

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		//	Parameter
		ProcessInfoParameter[] para = getParameter();
	}	//	prepare


	/**
	 *  Perform process.
	 *  @return Message to be translated
	 *  @throws Exception
	 */
	protected String doIt() throws java.lang.Exception 
	{ 
		updateBalance(); 
		return "";
	}	//	doIt

	/**
	 * 	Delete Balances
	 * 	@param C_AcctSchema_ID	accounting schema 0 for all
	 *  @return Message to be translated
	 */
	public static void deleteBalance ()
	{
		// StringBuffer sql = new StringBuffer ("Truncate Fact_Acct_Balance_KFG");
		StringBuffer sql = new StringBuffer ("delete from Fact_Acct_Balance_KFG where dateacct::date>='2024-07-01' ");
		DB.executeUpdate(sql.toString(), null);	//	out of trx
	}	//	deleteBalance

	/**
	 * 	Update / Create Balances.
	 * 	Called from FinReport, FactAcctReset (indirect)
	 * 	@param C_AcctSchema_ID	accounting schema
	 * 	@param deleteFirst delete (all) balances first
	 *  @return Message to be translated
	 */
	public static String updateBalance ()
	{
		int no=0;
		long start = System.currentTimeMillis();
		deleteBalance();

		String sql = null;
		/** Insert		**/
/**	Blocked by Shohorab		
		sql = "INSERT INTO Fact_Acct_Balance_KFG "
			+ "(AD_Client_ID, AD_Org_ID, C_AcctSchema_ID, DateAcct,"
			+ " Account_ID, PostingType, M_Product_ID, C_BPartner_ID,"
			+ "	C_Project_ID, AD_OrgTrx_ID,	C_SalesRegion_ID,C_Activity_ID,"
			+ " C_Campaign_ID, C_LocTo_ID, C_LocFrom_ID, User1_ID, User2_ID, GL_Budget_ID,"
			+ " AmtAcctDr, AmtAcctCr, Qty) "
		//
			+ "SELECT AD_Client_ID, AD_Org_ID, C_AcctSchema_ID, TRUNC(DateAcct),"
			+ " Account_ID, PostingType, M_Product_ID, C_BPartner_ID,"
			+ " C_Project_ID, AD_OrgTrx_ID, C_SalesRegion_ID,C_Activity_ID,"
			+ " C_Campaign_ID, C_LocTo_ID, C_LocFrom_ID, User1_ID, User2_ID, GL_Budget_ID,"
			+ " COALESCE(SUM(AmtAcctDr),0), COALESCE(SUM(AmtAcctCr),0), COALESCE(SUM(Qty),0) "
			+ "FROM Fact_Acct a "
			
			+ "GROUP BY AD_Client_ID,AD_Org_ID, C_AcctSchema_ID, TRUNC(DateAcct),"
			+ " Account_ID, PostingType, M_Product_ID, C_BPartner_ID,"
			+ " C_Project_ID, AD_OrgTrx_ID, C_SalesRegion_ID, C_Activity_ID,"
			+ " C_Campaign_ID, C_LocTo_ID, C_LocFrom_ID, User1_ID, User2_ID, GL_Budget_ID";
			*/
		sql = "INSERT INTO Fact_Acct_Balance_KFG "
				+ "(AD_Client_ID, AD_Org_ID, AD_Table_ID, C_AcctSchema_ID, C_Period_ID, DateAcct,"
				+ " Account_ID, PostingType, M_Product_ID, C_BPartner_ID, "
				+ " C_Activity_ID,"
				+ " AmtAcctDr, AmtAcctCr, Qty) "
			//
				+ "SELECT AD_Client_ID, AD_Org_ID, AD_Table_ID, C_AcctSchema_ID, C_Period_ID, (select enddate::date from c_period p where p.c_period_id = a.c_period_id) as dateacct,"
				+ " Account_ID, PostingType, M_Product_ID,"
				+ " C_BPartner_ID, C_Activity_ID,"
				+ " COALESCE(SUM(AmtAcctDr),0), COALESCE(SUM(AmtAcctCr),0), COALESCE(SUM(case when ad_table_id != 53035 then Qty else (select coalesce((case cc.costcollectortype when '100' then cc.movementqty else cc.movementqty*-1 end),0) from pp_cost_collector cc where a.ad_table_id = 53035 and cc.pp_cost_collector_id = a.record_id) end),0) "
				+ "FROM Fact_Acct a where dateacct::date>='2024-07-01' "
				
				+ "GROUP BY AD_Client_ID,AD_Org_ID, AD_Table_ID, C_AcctSchema_ID, C_Period_ID,"
				+ " Account_ID, PostingType, M_Product_ID,"
				+ " C_BPartner_ID, C_Activity_ID";
		no = DB.executeUpdate(sql, null);
		s_log.fine("Inserts=" + no);

		start = System.currentTimeMillis() - start;
		s_log.info((start/1000) + " sec");
		return "";
	}	//	updateBalance

	/**************************************************************************
	 * 	Test
	 * 	@param args ignored
	 */
	public static void main(String[] args)
	{
		FinBalanceKFG finBalance1 = new FinBalanceKFG();
	}	//	main

}	//	FinBalanceKFG
