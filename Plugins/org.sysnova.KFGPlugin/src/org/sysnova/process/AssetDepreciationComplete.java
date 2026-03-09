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
import java.sql.Timestamp;

import org.compiere.model.MAsset;
import org.compiere.model.X_A_Depreciation_Workfile;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  @author shyamal@sysnova.com on 17-02-2020
 */
public class AssetDepreciationComplete extends SvrProcess
{
	private int 			m_AD_Org_ID = 0;
	private int 			m_A_Asset_Group_ID = 0;
	private int 			m_A_Asset_ID = 0;
	private Timestamp		m_DateAcct = null;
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
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DateAcct"))
				m_DateAcct = (Timestamp)para[i].getParameter();
			else if (name.equals("A_Asset_Group_ID"))
				m_A_Asset_Group_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("A_Asset_ID"))
				m_A_Asset_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else
				log.info("prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	protected String doIt() throws java.lang.Exception
	{
		String assetGrp="";
		String asset="";
		int cnt=0;
		if(m_A_Asset_Group_ID>0)
			 assetGrp=" and a.A_Asset_Group_ID="+m_A_Asset_Group_ID+" ";
		if(m_A_Asset_ID>0)
			 asset=" and a.A_Asset_ID="+m_A_Asset_ID+" ";
		
		String sql="select a_asset_id,depforecast,cntperiod,a_asset_cost,(a_asset_cost-depforecast) as calaccumdep" + 
				" from("+
				" select a_asset_id,cntperiod,a_asset_cost,case when depforecast>a_asset_cost then a_asset_cost else depforecast end as depforecast" + 
				" from(" + 
				" select distinct a.a_asset_id,count(1)::numeric as cntperiod,wf.a_asset_cost,sum(expense) as depforecast" + 
				" from a_asset a" + 
				" join a_depreciation_exp exp on(a.a_asset_id=exp.a_asset_id)" + 
				" join a_depreciation_workfile wf on(a.a_asset_id=wf.a_asset_id)" + 
				" where a.ad_org_id="+m_AD_Org_ID+" and a_entry_type='DEP' and exp.processed='Y' and expense>0" + 
				" "+assetGrp+
				" "+asset+
				" and exp.dateacct<='"+m_DateAcct+"' and a.IsFullyDepreciated='N'" + 
				" group by a.a_asset_id,wf.a_asset_cost" + 
				" order by a.a_asset_id" + 
				" ) as f"+
				" ) as p where depforecast>0";	

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int asset_id=0;
		BigDecimal depexp=Env.ZERO;
		int periodCnt=0;
		BigDecimal calAccumDep=Env.ZERO;
	try {
		pstmt = DB.prepareStatement (sql,get_TrxName());
		rs = pstmt.executeQuery();
		while (rs.next())
		{
			asset_id=rs.getInt("a_asset_id");
			depexp=rs.getBigDecimal("depforecast");
			periodCnt=rs.getInt("cntperiod");
			calAccumDep=rs.getBigDecimal("calaccumdep");
			cnt++;
			updateDepWorkfile(asset_id, depexp, periodCnt, calAccumDep);
		}
		updateDepExp(asset_id);
		
		}catch (Exception e) {
			rollback();
			return "Transacton Roll Backed";
		}
	finally {
		DB.close(rs, pstmt);
		rs=null;pstmt=null;
		}
	return cnt+": Asset updated";
	}	//	doIt
	
	void updateDepWorkfile(int asset_id, BigDecimal depexp, int periodCnt, BigDecimal calAccumDep)
	{
		String sql="select a_depreciation_workfile_id from a_depreciation_workfile where isactive='Y' and a_asset_id="+asset_id+"";
		int a_depreciation_workfile_id=DB.getSQLValue(get_TrxName(), sql);
		if(a_depreciation_workfile_id>0)
		{
			X_A_Depreciation_Workfile wf=new X_A_Depreciation_Workfile(getCtx(),a_depreciation_workfile_id,get_TrxName());
			wf.setA_Accumulated_Depr(depexp);
			wf.setA_Accumulated_Depr_F(depexp);
			wf.setA_Asset_Remaining(calAccumDep);
			wf.setA_Asset_Remaining_F(calAccumDep);
			///wf.setA_Calc_Accumulated_Depr(calAccumDep);
			///wf.setA_Period_Posted(periodCnt);
			wf.setA_Current_Period(periodCnt);
			boolean datasaved=wf.save();
			if(datasaved)
			{
				///updateDepExp(asset_id);
				if(wf.getUseLifeMonths()==periodCnt)
				{
					//MAsset asset= new MAsset(getCtx(), asset_id, get_TrxName());
				//	asset.setIsFullyDepreciated(true);
					//asset.save();
					 updateAsset(asset_id);			}
			}
		}
	}
	
	void updateDepExp(int asset_id)
	{
		String sql="update a_depreciation_exp set processed='N' where isactive='Y' and ad_org_id="+m_AD_Org_ID+" and dateacct>'"+m_DateAcct+"'";//and a_asset_id="+asset_id+"
		int no = DB.executeUpdate (sql,get_TrxName());
		System.out.println(no);
	}

	void updateAsset(int asset_id)
	{
		String sql="update A_asset set IsFullyDepreciated='Y' where isactive='Y' and a_asset_id="+asset_id+"";
		int no = DB.executeUpdate (sql,get_TrxName());
		System.out.println(no);
	}
}
