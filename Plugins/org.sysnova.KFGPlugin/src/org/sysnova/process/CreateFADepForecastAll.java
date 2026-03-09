/******************************************************************************
 * The contents of this file are subject to the   Compiere License  Version 1.1
 * ("License"); You may not use this file except in compliance with the License
 * You may obtain a copy of the License at http://www.compiere.org/license.html
 * Software distributed under the License is distributed on an  "AS IS"  basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License for
 * the specific language governing rights and limitations under the License.
 * The Original Code is                  Compiere  ERP & CRM  Business Solution
 * The Initial Developer of the Original Code is Jorg Janke  and ComPiere, Inc.
 *
 * Copyright (C) 2005 Robert KLEIN. robeklein@gmail.com * 
 * Contributor(s): ______________________________________.
 *****************************************************************************/
package org.idempiere.fa.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.compiere.model.MDepreciationWorkfile;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

/**
 *	Create Depreciation Forecast
 *	
 *  @author shyamal@sysnova.com
 */

public class CreateFADepForecastAll extends SvrProcess
{

	private int m_A_Asset_ID = 0;
	private boolean	m_DeleteOld = false;
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("A_Asset_ID"))
				m_A_Asset_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DeleteOld"))
				m_DeleteOld = "Y".equals(para[i].getParameter());
			else
				log.info("prepare - Unknown Parameter: " + name);
		}
	}	//	prepare
	
	/**
	 * 	Create Depreciation Workfile
	 */
	protected String doIt() throws java.lang.Exception
	{
		String msg="";
		String deletedata=" ";
		///
		int counter=0;
		PreparedStatement pstmt=null;
		ResultSet rs = null;
		String sql_assetlist="select distinct a_asset_id from a_depreciation_workfile where ad_org_id=1000435 and dateacct>='2023-10-31'";
		try {
			pstmt = DB.prepareStatement (sql_assetlist,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
			int m_A_Asset_ID=rs.getInt("a_asset_id");
		if(!m_DeleteOld)
		{
			deletedata="and processed='N'";
		}

		String sql="select coalesce(A_Depreciation_Workfile_id,0) from A_Depreciation_Workfile where A_Asset_ID="+m_A_Asset_ID+"";
		int workfile_id=DB.getSQLValue(get_TrxName(), sql);
		if(workfile_id>0)
		{
			MDepreciationWorkfile wk = new MDepreciationWorkfile(getCtx(), workfile_id, get_TrxName());
			wk.buildDepreciation();
			counter++;
			msg=counter+" Forecast created";
			System.out.println("AssetID:"+m_A_Asset_ID);
			
		}
		else
			msg="Forecast not created, Asset balance not found";
			}
		}catch (Exception e) {
			// TODO: handle exception
		}
		finally {
			DB.close(rs, pstmt);
		}
	return msg;
			
	}
}	//	BuildDepForecastFile