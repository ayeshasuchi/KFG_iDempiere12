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
 *  @version $Id: MTransactionBalance.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 *  @author Low Heng Sin
 *  - Make always delete + insert to resolved Feature Request [ 1557707 ] and
 *    bug [1619917]
 */
public class MTransactionBalance extends SvrProcess
{
	/**
	 * 	Financial Report Constructor
	 */
	public MTransactionBalance()
	{
		super();
		log.info(" ");
	}	//	MTransactionBalance

	/**	Logger							*/
	protected static CLogger		s_log = CLogger.getCLogger (MTransactionBalance.class);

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
		StringBuffer sql = new StringBuffer ("Truncate m_transaction_balance");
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
		sql = "INSERT INTO m_transaction_balance "
				+ "(m_locator_id, m_product_id, movementdate, movementqty) "
			//
				+ "SELECT m_locator_id, m_product_id, date_trunc('month', movementdate::date) as datetrx, sum(movementqty) as movementqty "
				+ "FROM m_transaction trx "
				+ "GROUP BY m_locator_id, m_product_id, datetrx "
				+ "order by m_locator_id, m_product_id, datetrx ";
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
		MTransactionBalance finBalance1 = new MTransactionBalance();
	}	//	main

}	//	MTransactionBalance
