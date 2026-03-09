/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
package org.compiere.model;


import java.util.Properties;

import org.compiere.util.DB;
import org.compiere.util.Env;



public class MMPFRegistration extends X_T_MPF_Registration //implements DocAction
{

	public MMPFRegistration(Properties ctx, int T_MPF_Registration_ID, String trxName) {
		super(ctx, T_MPF_Registration_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	/**************************************************************************
	 * 	Before Save
	 *	@param newRecord new
	 *	@return save
	 */
	protected boolean beforeSave (boolean newRecord)
	{
		if(getWeight().compareTo(Env.ZERO) != 1)
		{
			log.saveError("Please enter weight (As Per Challan).", "");
			return false;
		}
		
		if (newRecord || is_ValueChanged("MPF_No"))
		{
			
			//String value = getValue().substring(5, 6);
			Long beginTine = (new java.util.Date()).getTime();

			
			setMPF_No(beginTine.toString());
		}
		
		return true;
		
	}
	
	/**
	 * 	After Save
	 *	@param newRecord new
	 *	@param success success
	 *	@return saved
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		if (!success)
			return success;
		
		String value = getValue().substring(4, 7);
		

		String mpfNew = getMPF_No()+""+value;
		
		if(mpfNew.length() <= 13)
		{
			String sql = "UPDATE T_MPF_Registration"
				+ " SET mpf_no= '" + mpfNew
				+ "'"
				+ " WHERE T_MPF_Registration_ID=" + getT_MPF_Registration_ID();
			int no = DB.executeUpdateEx(sql, get_TrxName());
		}
		
		return true;
		
	}
		
	
	
		

}

