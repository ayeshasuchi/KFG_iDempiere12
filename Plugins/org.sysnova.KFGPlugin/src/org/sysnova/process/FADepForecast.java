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
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import org.compiere.model.MAssetAcct;
import org.compiere.model.MDepreciationWorkfile;
import org.compiere.model.X_A_Asset;
import org.compiere.model.X_A_Depreciation;
import org.compiere.model.X_A_Depreciation_Convention;
import org.compiere.model.X_A_Depreciation_Exp;
import org.compiere.model.X_A_Depreciation_Forecast;
import org.compiere.model.X_A_Depreciation_Method;
import org.compiere.model.X_A_Depreciation_Workfile;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.model.X_A_Depreciation_ForecastExt;

/**
 * Build Depreciation Forecast File
 * 
 * @author Rob Klein
 * @version $Id: BuildDepForecastFile.java,v 1.0 $
 */

public class FADepForecast extends SvrProcess {
	/** Record ID */
	private int p_Depreciation_Build_ID = 0;
	private boolean m_DeleteOld = false;
	int ad_org_id = 0;

	Trx trx = null;

	/**
	 * Prepare - e.g., get Parameters.
	 */
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("DeleteOld"))
				m_DeleteOld = "Y".equals(para[i].getParameter());
			else
				log.info("prepare - Unknown Parameter: " + name);
		}
		p_Depreciation_Build_ID = getRecord_ID();
	} // prepare

	/**
	 * Build Depreciation Workfile
	 * 
	 * @return info
	 * @throws Exception
	 */
	protected String doIt() throws java.lang.Exception {
		DateFormat dateFormat1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date dateStart = new Date();

		log.info("doIt - Depreciation_Build_ID=" + p_Depreciation_Build_ID);
		if (p_Depreciation_Build_ID == 0)
			throw new IllegalArgumentException("No Record");
		String clientCheck = " AND AD_Client_ID=" + getAD_Client_ID();
		//
		int no = 0;

		X_A_Depreciation_ForecastExt DepBuild = new X_A_Depreciation_ForecastExt(getCtx(), p_Depreciation_Build_ID,
				get_TrxName());// get_TrxName());
		ad_org_id = DepBuild.getAD_Org_ID();
		String assetandassetgroup = " ";

		if (DepBuild.getAD_Org_ID() <= 0) {
			addLog("select Organization");
			return "";
		}

		if (DepBuild.getA_Asset_Group_ID() > 0) {
			assetandassetgroup = " AND A_ASSET.A_Asset_Group_ID=" + DepBuild.getA_Asset_Group_ID();
		}
		if (DepBuild.getA_Asset_ID() > 0) {
			assetandassetgroup = " AND A_ASSET.A_Asset_ID=" + DepBuild.getA_Asset_ID();
		}
		if (DepBuild.getA_Asset_Group_ID() > 0 && DepBuild.getA_Asset_ID() > 0) {
			assetandassetgroup = " AND A_ASSET.A_Asset_Group_ID=" + DepBuild.getA_Asset_Group_ID()
					+ " AND A_ASSET.A_Asset_ID=" + DepBuild.getA_Asset_ID();
		}

		if (DepBuild.getA_Asset_Group_ID() > 0 && DepBuild.getA_Asset_ID() > 0) {
			X_A_Asset asset = new X_A_Asset(getCtx(), DepBuild.getA_Asset_ID(), get_TrxName());// get_TrxName());
			if (asset.getA_Asset_Group_ID() != DepBuild.getA_Asset_Group_ID()) {
				addLog("Asset is not under this asset group");
				return "";
			}
		}

		PreparedStatement pstmtAG = null;
		ResultSet rsAG = null;

		String sqlAG = "select distinct ag.a_asset_group_id,ag.name" + " from a_asset_group ag"
				+ " join a_asset on(ag.a_asset_group_id=A_ASSET.a_asset_group_id)" + " where ag.ad_client_id="
				+ getAD_Client_ID() + " and A_ASSET.ISFULLYDEPRECIATED = 'N' and a_asset.ad_org_id="
				+ DepBuild.getAD_Org_ID() + " and a_asset.assetservicedate is not null "
				+ " and exists(select 1 from A_ASSET where A_ASSET.a_asset_group_id=ag.a_asset_group_id and A_ASSET.ad_org_id="
				+ DepBuild.getAD_Org_ID() + ") "
				+ " and a_asset.a_asset_id not in(select distinct a.a_asset_id from a_asset a join a_depreciation_exp exp on(a.a_asset_id=exp.a_asset_id) "
				/// +" where exp.a_entry_type='DEP' and exp.processed='Y' and
				/// exp.ad_org_id="+DepBuild.getAD_Org_ID()+")"
				+ "	where exp.a_entry_type='DEP' and exp.ad_org_id=" + DepBuild.getAD_Org_ID() + ")"
				+ assetandassetgroup + " order by ag.a_asset_group_id";

		try {
			pstmtAG = DB.prepareStatement(sqlAG, get_TrxName());
			rsAG = pstmtAG.executeQuery();
			while (rsAG.next()) {
				BigDecimal Asset_Group_ID = rsAG.getBigDecimal(1);
				trx = Trx.get(Trx.createTrxName("FAForecast"), true);
				trx.start();
				if (trx.isActive()) {
					/// set_TrxName(get_TrxName());
				} else { // Transaction is not active
					if (trx != null) {
						trx.close();
						trx = null;/// set_TrxName(null);
					}
					throw new IllegalArgumentException(
							"Transaction s unable to Active.Please try again after 5 Minutes.");
				}
				String assetid = "";
				String assetiidd = "";

				if (DepBuild.getA_Asset_ID() > 0) {
					assetid = " AND A_Asset_ID=" + DepBuild.getA_Asset_ID();

					assetiidd = " AND A_ASSET.A_Asset_ID=" + DepBuild.getA_Asset_ID();
				}
				/*
				 * String sql = null; sql = "DELETE FROM A_DEPRECIATION_EXP " +
				 * " WHERE PostingType = '"+DepBuild.getPostingType()+"' " +
				 * " and AD_Org_ID="+DepBuild.getAD_Org_ID()+" " +
				 * " and exists(select 1 from a_asset a where a.a_asset_id=A_DEPRECIATION_EXP.a_asset_id and a.AD_Org_ID="
				 * +DepBuild.getAD_Org_ID()+" and a.a_asset_group_id="+Asset_Group_ID+")" +
				 * " and A_Entry_Type = 'DEP'" + " and processed = 'N'" + assetid + clientCheck;
				 * 
				 * no = DB.executeUpdate(sql,trx.getTrxName());//get_TrxName());
				 * log.info("doIt - Clear DepExpense = " + no);
				 */

				/// added by shyamal set a_accumulated_depr=0 ,a_calc_accumulated_depr=0
				/*
				 * String sql1 =
				 * "UPDATE A_DEPRECIATION_WORKFILE SET A_CURR_DEP_EXP = 0, A_CURRENT_PERIOD = 0 WHERE POSTINGTYPE"
				 * + " = '" + DepBuild.getPostingType() + "' " +
				 * " and AD_Org_ID="+DepBuild.getAD_Org_ID()+" " + assetid + clientCheck;
				 * 
				 * ///no = DB.executeUpdate(sql1,get_TrxName());
				 * log.info("doIt - DepExpense Reset= " + no);
				 */
				String sql2 = " SELECT A_ASSET.A_ASSET_ID, A_ASSET.USELIFEYEARS, A_ASSET.USELIFEMONTHS, A_ASSET.LIFEUSEUNITS, "
						+ " A_ASSET.USEUNITS, A_ASSET.ISOWNED, A_ASSET.ISDISPOSED,A_DEPRECIATION_WORKFILE.A_PERIOD_POSTED, "
						+ " A_DEPRECIATION_WORKFILE.A_CURR_DEP_EXP, A_ASSET.ASSETDEPRECIATIONDATE, A_ASSET.ISFULLYDEPRECIATED, "
						+ " A_ASSET.ASSETSERVICEDATE, A_DEPRECIATION_WORKFILE.A_ASSET_ID as v_Asset_ID, A_DEPRECIATION_WORKFILE.POSTINGTYPE, "
						+ " A_DEPRECIATION_FORECAST.A_START_ASSET_ID, A_DEPRECIATION_FORECAST.A_END_ASSET_ID, coalesce(A_DEPRECIATION_WORKFILE.A_ACCUMULATED_DEPR,0) as A_ACCUMULATED_DEPR,"
						+ " A_DEPRECIATION_FORECAST.AD_CLIENT_ID, A_DEPRECIATION_FORECAST.AD_ORG_ID, coalesce(A_DEPRECIATION_WORKFILE.A_SALVAGE_VALUE,0) as A_SALVAGE_VALUE,"
						+ " A_DEPRECIATION_FORECAST.CREATEDBY, A_DEPRECIATION_FORECAST.UPDATEDBY, A_DEPRECIATION_FORECAST.POSTINGTYPE as v_PostingType,"
						+ " A_DEPRECIATION_WORKFILE.A_DEPRECIATION_WORKFILE_ID, A_DEPRECIATION_FORECAST.DATEDOC, A_DEPRECIATION_WORKFILE.A_ASSET_COST"
						+ " FROM A_ASSET join A_DEPRECIATION_WORKFILE on(A_ASSET.A_ASSET_ID = A_DEPRECIATION_WORKFILE.A_ASSET_ID) join A_DEPRECIATION_FORECAST on(A_ASSET.AD_Org_ID = A_DEPRECIATION_FORECAST.AD_Org_ID)"
						+ " WHERE A_ASSET.ISOWNED = 'Y' "
						+ " AND A_ASSET.ISFULLYDEPRECIATED = 'N' AND A_ASSET.ISDEPRECIATED = 'Y' and A_ASSET.ASSETSERVICEDATE is not null"
						+ " AND A_DEPRECIATION_WORKFILE.POSTINGTYPE = ? and A_DEPRECIATION_FORECAST_id="
						+ p_Depreciation_Build_ID + " " + assetiidd + " and A_ASSET.A_Asset_Group_ID=" + Asset_Group_ID
						+ "" + " order by A_ASSET.A_ASSET_ID";

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				pstmt = DB.prepareStatement(sql2, trx.getTrxName());// get_TrxName());
				try {

					pstmt.setString(1, DepBuild.getPostingType());
					;
					;
					rs = pstmt.executeQuery();
					int cnt = 0;
					while (rs.next()) {
						if (isAssetAlreadyForecasted(rs.getInt("A_Asset_ID"), ad_org_id))
							continue;
						/// X_A_Depreciation_Workfile wk = new X_A_Depreciation_Workfile (getCtx(),
						/// rs.getInt("A_DEPRECIATION_WORKFILE_ID"), trx.getTrxName());//get_TrxName());
						MDepreciationWorkfile wk = new MDepreciationWorkfile(getCtx(),
								rs.getInt("A_DEPRECIATION_WORKFILE_ID"), trx.getTrxName());// get_TrxName());
						MAssetAcct assetacct = getA_AssetAcct(wk, null, trx.getTrxName());// get_TrxName());
						if (assetacct == null)
							continue;
						wk.buildDepreciation();

						cnt++;
						System.out.println(cnt);
						processedForecast(wk.getA_Asset_ID());
					}
					if (rs != null) {
						rs.close();
						rs = null;
					}
					if (pstmt != null) {
						pstmt.close();
						pstmt = null;
					}
					if (cnt == 0) {
						addLog("No Forecast Created");
					}
				}

				///////////////

				////////////////////
				catch (Exception e) {
					log.info("getAssets" + e);
					e.printStackTrace();
				} finally {
					try {
						DB.close(rs, pstmt);
					} catch (Exception e) {
					}
					pstmt = null;
					rs = null;
				}

				/////////
				try {
					trx.commit();
				} catch (Exception e1) {
					try {
						trx.rollback();
						if (trx != null) {
							trx.close();
							trx = null;
						}
						throw new IllegalArgumentException("Not Save Successfully");
					} catch (Exception e11) {
						{
							trx.close();
							trx = null;
						}
						throw new IllegalArgumentException("Not Save Successfully");
					}
				}
				if (trx != null) {
					trx.close();
					trx = null;
				}
				System.out.println("Asset_Group_ID= " + Asset_Group_ID + " Completed");
			}

		} catch (Exception e) {
			log.info("getAssets" + e);
			throw new IllegalArgumentException("Not Save Successfully." + e);
		} finally {
			try {
				DB.close(rsAG, pstmtAG);
				if (trx != null) {
					trx.close();
					trx = null;
				}
			} catch (Exception e) {
				throw new IllegalArgumentException("Not Save Successfully." + e);
			}
			pstmtAG = null;
			rsAG = null;
		}
		DepBuild.setProcessed(true);
		DepBuild.save();

		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		System.out.println("Completed On: " + dateFormat.format(date));
		addLog("Started On: " + dateFormat1.format(dateStart) + " and Completed On: " + dateFormat.format(date));
		////////
		return "";
	} // doIt

	/*
	 * private String m_trxName = null; public void set_TrxName (String trxName) {
	 * m_trxName = trxName; } // setTrx
	 * 
	 * 
	 * public String get_TrxName() { return m_trxName; } // getTrx
	 */
	private void processedForecast(int A_Asset_ID) {
		int no = DB.executeUpdateEx("UPDATE A_Depreciation_Exp SET processed='Y' WHERE A_Asset_ID=" + A_Asset_ID,
				trx.getTrxName());// get_TrxName());
		System.out.println(no);
	}

	public MAssetAcct getA_AssetAcct(X_A_Depreciation_Workfile wf, Timestamp dateAcct, String trxName) {
		return MAssetAcct.forA_Asset_ID(getCtx(), wf.getC_AcctSchema_ID(), wf.getA_Asset_ID(), wf.getPostingType(),
				dateAcct, trxName);
	}

	public boolean isAssetAlreadyForecasted(int A_Asset_ID, int AD_Org_ID) {
		boolean isAssetForecasted = false;
		String sql = "select distinct a_asset_id from a_depreciation_Exp where ad_org_id=" + AD_Org_ID
				+ " and a_asset_id=" + A_Asset_ID + "";
		int assetID = DB.getSQLValue(null, sql);
		if (assetID > 0)
			isAssetForecasted = true;
		return isAssetForecasted;
	}
} // BuildDepForecastFile