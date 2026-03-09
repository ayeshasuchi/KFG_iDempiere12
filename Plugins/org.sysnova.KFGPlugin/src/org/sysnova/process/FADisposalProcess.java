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
package org.idempiere.fa.process;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.model.MAssetDisposed;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
 
/**
 *  Open Project.
 *  Opening project will automatically create asset and asset addition
 *
 *	@author zuhri utama
 */
public class FADisposalProcess extends SvrProcess
{
	/** DateTrx for create asset	*/
	private Timestamp	m_DateTrx = null;
	private int m_Ad_Org_ID=0;
	private int m_A_Asset_ID=0;
	private String message = "";
	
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
			else if (para[i].getParameterName().equalsIgnoreCase("AD_Org_ID")) {
				m_Ad_Org_ID = para[i].getParameterAsInt();
			}
			else if (para[i].getParameterName().equalsIgnoreCase("A_Asset_ID")) {
				m_A_Asset_ID = para[i].getParameterAsInt();
			}
//			else if (para[i].getParameterName().equalsIgnoreCase("DateTrx")) {
//				m_DateTrx = (Timestamp)para[i].getParameter();
//			}
			else {
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
			}
		}
		
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{
		ArrayList assetDataList = new ArrayList(); //by ayesha@31jul2024 for process excess time issue
		PreparedStatement pstmt= null;
		ResultSet rs = null;
		
		String ext_assetid="";
		if(m_A_Asset_ID>0)
		{
			ext_assetid=" and a.a_asset_id="+m_A_Asset_ID+"";
		}
		int counter=0;
		String sql="select distinct a.a_asset_id,coalesce(w.a_asset_cost,0) as a_asset_cost,coalesce(w.a_accumulated_depr,0) as a_accumulated_depr \n"
				+ "from a_asset a \n"
				+ "join a_depreciation_workfile w on(a.a_asset_id=w.a_asset_id) \n"
				+ "where a.isactive ='Y' and (w.a_asset_cost>0 and w.a_asset_cost<10000) \n"
				+ "and a.isdisposenotallow ='N' \n"
				+ "and a.ad_org_id="+m_Ad_Org_ID+" \n"
				///+ "and a.a_asset_id=1010815 \n"
				+ "and a.name not ilike '%land%' \n"
				+ ""+ext_assetid+" \n"
				+ "and a.a_asset_id not in(select a_asset_id from a_asset_disposed where docstatus='CO' and ad_org_id="+m_Ad_Org_ID+")";
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				//by ayesha@31jul2024  a_asset_id,a_asset_cost,a_accumulated_depr
				Vector aline  = new Vector();
				aline.add(rs.getInt(1)); //a_asset_id 0
				aline.add(rs.getBigDecimal(2)); //a_asset_cost 1
				aline.add(rs.getBigDecimal(3)); //a_accumulated_depr 2
				assetDataList.add(aline);
				/*
				MAssetDisposed disp=new MAssetDisposed(getCtx(), 0, get_TrxName());
				disp.setAD_Org_ID(m_Ad_Org_ID);
				///disp.setDateAcct(new Timestamp(System.currentTimeMillis()));
				disp.setDateAcct(Timestamp.valueOf("2024-06-30 00:00:00.0"));
				disp.setDateDoc(Timestamp.valueOf("2024-06-30 00:00:00.0"));
				disp.setA_Disposed_Date(Timestamp.valueOf("2024-06-30 00:00:00.0"));
				disp.setA_Asset_ID(rs.getInt("a_asset_id"));
				disp.setA_Disposed_Method("S");
				disp.setIsDisposed(false);
				//disp.setA_Asset_Status("DI");
				disp.setA_Asset_Cost(rs.getBigDecimal("a_asset_cost"));
				disp.setA_Accumulated_Depr(rs.getBigDecimal("a_accumulated_depr"));
				disp.setA_Accumulated_Depr_Delta(rs.getBigDecimal("a_accumulated_depr"));
				disp.setA_Disposal_Amt(rs.getBigDecimal("a_asset_cost").subtract(rs.getBigDecimal("a_accumulated_depr")));
				disp.setExpense(rs.getBigDecimal("a_asset_cost").subtract(rs.getBigDecimal("a_accumulated_depr")));
				//
				disp.setDocAction("CO");
				boolean isDispose=disp.save();
				if(isDispose)
					disp.processIt(MAssetDisposed.DOCACTION_Complete);;
				disp.saveEx();
				counter++;
				System.out.println(counter+":"+disp.getA_Asset_ID());
				log.info(counter+":dispose assetID:"+disp.getA_Asset_ID());
				*/
			}	
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, "", e);
		}
		finally {
			DB.close(rs, pstmt);
			rs=null;
			pstmt=null;
		}
		
		//by ayesha@31jul2024
		boolean isCommit=true;
		String errMsg = "";
		int assetNo = assetDataList.size();
		for (int i = 0; i < assetDataList.size(); i++) {
			isCommit = true;
			Vector aline = (Vector) assetDataList.get(i);

			int a_asset_id = (Integer) aline.get(0);
			BigDecimal a_asset_cost = (BigDecimal) aline.get(1);
			BigDecimal a_accumulated_depr = (BigDecimal) aline.get(2);

			MAssetDisposed disp=new MAssetDisposed(getCtx(), 0, get_TrxName());
			disp.setAD_Org_ID(m_Ad_Org_ID);
			///disp.setDateAcct(new Timestamp(System.currentTimeMillis()));
			disp.setDateAcct(Timestamp.valueOf("2024-06-30 00:00:00.0"));
			disp.setDateDoc(Timestamp.valueOf("2024-06-30 00:00:00.0"));
			disp.setA_Disposed_Date(Timestamp.valueOf("2024-06-30 00:00:00.0"));
			disp.setA_Asset_ID(a_asset_id);
			disp.setA_Disposed_Method("S");
			disp.setIsDisposed(true);
			//disp.setA_Asset_Status("DI");
			/*
			disp.setA_Asset_Cost(a_asset_cost);
			disp.setA_Accumulated_Depr(a_accumulated_depr);
			disp.setA_Accumulated_Depr_Delta(a_accumulated_depr);
			disp.setA_Disposal_Amt(a_asset_cost.subtract(a_accumulated_depr));
			disp.setExpense(a_asset_cost.subtract(a_accumulated_depr));
			*/
			//
			disp.setDocAction("CO");
			boolean isDispose=disp.save();
			
			if(isDispose) {
				boolean isProcessed= disp.processIt(MAssetDisposed.DOCACTION_Complete);
				if(!isProcessed) {
					isCommit=false;
					errMsg=errMsg+"<br> <font color=red size=3>Error : MAssetDisposed Not Saved for Asset_ID: "+a_asset_id
							+" ; "+disp.getProcessMsg();
				}else {
					if(!disp.save())
					{	
						isCommit=false;
						errMsg=errMsg+"<br> <font color=red size=3>Error : MAssetDisposed Not Completed for Asset_ID: "+a_asset_id
								+" ; "+disp.getProcessMsg();
					}else {
						counter++;
						System.out.println(counter+":"+disp.getA_Asset_ID());
						log.info(counter+":dispose assetID:"+disp.getA_Asset_ID());
					}
				}
			}else {
				isCommit=false;
				errMsg=errMsg+"<br> <font color=red size=3>Error : MAssetDisposed Not Saved for Asset_ID: "+a_asset_id
						+" ; "+disp.getProcessMsg();
			}
			
			//commit each trx
			if(isCommit) {
				this.commit();
			}else{
				this.rollback();
			}
		}
		//end
				
		return "No of Asset: "+assetNo+"; Asset Disposed: "+counter+"<br>"+errMsg;
	}	//	doIt
}