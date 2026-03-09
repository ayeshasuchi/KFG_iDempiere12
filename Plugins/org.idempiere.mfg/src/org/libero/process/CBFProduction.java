package org.libero.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.wf.MWorkflow;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.libero.process.CreatePPOrderIssueAndReceipt;

public class CBFProduction extends SvrProcess {
	ArrayList datafromApp = new ArrayList();
	ArrayList consumeList = new ArrayList();
	ArrayList feedList = new ArrayList();
	ArrayList datafromMove = new ArrayList();
	ArrayList runIDs = new ArrayList();
	Trx trx = null;
	Properties ctx = Env.getCtx();
	private String info = "";
	private int M_Locator_ID = 0;
	BigDecimal productQty = Env.ZERO;
	String runID = null;
	boolean isSave = false;
	static String errorMsg = null;
	String prevProductCode = "";
	int prevProduct_ID = 0;
	int AD_Org_ID = 0;
	Timestamp productiondate = null;
	HashMap isProductionOrderCreated = new HashMap();
	BigDecimal m_qty = Env.ZERO;
	String productinPlanId_str = "";
	int M_AttributeSetInstance_ID = 0;
	ArrayList productionOrderIDList = new ArrayList();
	int last_produced_product_ID = 0;
	int M_AttributeSetInstanceTo_ID = 0;
	String completedID = "";
	int OverHeadCharge_ID = 0;
	BigDecimal OverHeadamt = Env.ZERO;
	int p_M_Batch_ID = 0;
	int last_M_AttributeSetInstance_ID = 0;

	ArrayList errorBatchList = new ArrayList();

	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("M_Batch_ID"))
				p_M_Batch_ID = ((BigDecimal) para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}

	}

	@Override
	protected String doIt() throws Exception {

		int M_Batch_ID = 0;
		String batch = "";
		completedID = "";

		try {
			// if(p_M_Batch_ID >0) {
			errorBatchList.clear();
			datafromApp.clear();
			executeQueryFromAppData();

			for (int i = 0; i < datafromApp.size(); i++)
			// for (int i = 0; i < 4; i++)
			{
				prevProduct_ID = 0;
				productQty = Env.ZERO;
				consumeList.clear();
				m_qty = Env.ZERO;
				M_AttributeSetInstance_ID = 0;
				feedList.clear();
				productiondate = null;
				AD_Org_ID = 0;
				M_Locator_ID = 0;
				M_AttributeSetInstanceTo_ID = 0;
				OverHeadCharge_ID = 0;
				OverHeadamt = Env.ZERO;
				last_produced_product_ID = 0;
				last_M_AttributeSetInstance_ID = 0;
				Vector productLine = (Vector) datafromApp.get(i);
				M_Batch_ID = Integer.valueOf(productLine.get(9) + "").intValue();
				BigDecimal mortality = new BigDecimal(productLine.get(0) + "");

				X_M_Batch btch = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);
				if (btch.isClosed())
					continue;

				int feedCode1 = 0;
				int feedCode2 = 0;
				int feedCode3 = 0;

				if (productLine.get(1) != null) {
					feedCode1 = Integer.valueOf(productLine.get(1) + "").intValue();
				}
				if (productLine.get(2) != null) {
					feedCode2 = Integer.valueOf(productLine.get(2) + "").intValue();
				}
				if (productLine.get(3) != null) {
					feedCode3 = Integer.valueOf(productLine.get(3) + "").intValue();
				}
				// int feedCode2 = Integer.valueOf("0"+productLine.get(2)+"").intValue();
				// int feedCode3 = Integer.valueOf("0"+productLine.get(3)+"").intValue();

				BigDecimal fqty1 = new BigDecimal(productLine.get(4) + "");
				BigDecimal fqty2 = new BigDecimal(productLine.get(5) + "");
				BigDecimal fqty3 = new BigDecimal(productLine.get(6) + "");
				int t_cbfdailydata_ID = Integer.valueOf(productLine.get(7) + "").intValue();

				productiondate = (Timestamp) productLine.get(8);

				if (fqty1.compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();
					line.add(feedCode1);// feed1
					line.add(fqty1);// qty1
					line.add("Feed");
					consumeList.add(line);

					if (feedCode1 <= 0) {
						if (!errorBatchList.contains(M_Batch_ID)) {
							errorBatchList.add(M_Batch_ID);
						}
						info = info + "\nError: Batch: " + btch.getValue() + ", "
								+ " Feed1 code not found in app data table but qty exists.";

					}
				}
				if (fqty2.compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();
					line.add(feedCode2);// feed2
					line.add(fqty2);// qty2
					line.add("Feed");
					consumeList.add(line);

					if (feedCode2 <= 0) {
						if (!errorBatchList.contains(M_Batch_ID)) {
							errorBatchList.add(M_Batch_ID);
						}
						info = info + "\nError: Batch: " + btch.getValue() + ", "
								+ " Feed2 code not found in app data table but qty exists.";

					}
				}
				if (fqty3.compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();
					line.add(feedCode3);// feed3
					line.add(fqty3);// qty
					line.add("Feed");
					consumeList.add(line);

					if (feedCode3 <= 0) {
						if (!errorBatchList.contains(M_Batch_ID)) {
							errorBatchList.add(M_Batch_ID);
						}
						info = info + "\nError: Batch: " + btch.getValue() + ", "
								+ " Feed3 code not found in app data table but qty exists.";
					}
				}

				if (errorBatchList.contains(M_Batch_ID))
					continue;

				if (M_Batch_ID > 0) {
					System.out.println(M_Batch_ID);
					// OverHeadCharge_ID =findOverHead();
					// OverHeadamt = findOverHeadamt(M_Batch_ID);

					executeQueryFromBatch(M_Batch_ID, mortality);

					if ((productQty.compareTo(Env.ZERO) == 1) && (m_qty.compareTo(Env.ZERO) == 1)) {
						executeQueryFeedMove(M_Batch_ID, batch);
						executeQueryDailyMove(M_Batch_ID, batch);

						getOrgAndLoc(M_Batch_ID);

						MLocator locator = new MLocator(Env.getCtx(), M_Locator_ID, null);
						
						int bp_Org_ID = getbranch(btch.getC_BPartner_ID());
						
						if(AD_Org_ID != bp_Org_ID) {
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info = info + "Org mismatched ";
						}
						
						//============ayesha for new loc @26apr22
						if(!locator.getValue().contains("FarmerStore")) {
							
							if(!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info=info+"\nError: Batch: "+btch.getValue()+", "
									+ " Bird not available in FarmerStore locator";
						}
						//end
																		
						/*
						 * if(!locator.getValue().contains("FarmerStore")) {
						 * 
						 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
						 * info=info+"\nError: Batch: "+btch.getValue()+", " +
						 * " Bird not available in FarmerStore locator"; }
						 */
						int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
						MAcctSchema as = acctschemas[0];
						if (consumeList.size() > 0) {
							// =================inventory checking 28oct2021
							for (int j = 0; j < consumeList.size(); j++) {
								Vector proLine = (Vector) consumeList.get(j);
								BigDecimal consumeQty = (BigDecimal) proLine.get(1);
								int productId = Integer.valueOf(proLine.get(0) + "").intValue();

								MProduct mProduct = new MProduct(Env.getCtx(), productId, null);

								if (mProduct.get_ID() > 1) {
									String costingMethod = mProduct.getCostingMethod(as);
									if (costingMethod == null) {
										if (!errorBatchList.contains(M_Batch_ID)) {
											errorBatchList.add(M_Batch_ID);
										}
										info = info + "No Costing Method For Product: " + mProduct.getValue() + "-"
												+ mProduct.getName();
									}

									if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

										/*
										 * if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
										 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
										 * info=info
										 * +"COSTINGMETHOD_StandardCosting Mandatory For Product: "+mProduct.getValue()+
										 * "-"+mProduct.getName() ; }
										 */
										int M_AttributeSet_ID = mProduct.getM_AttributeSet_ID();
										if (M_AttributeSet_ID < 1) {
											if (!errorBatchList.contains(M_Batch_ID)) {
												errorBatchList.add(M_Batch_ID);
											}
											info = info + "M_AttributeSet_ID setup Not Found For Product: "
													+ mProduct.getValue() + "-" + mProduct.getName()
													+ " <br> Please contact with IT dept.";
										}
										if (mProduct != null && mProduct.get_ID() > 1 && mProduct.isItem()) {
											BigDecimal cost = getCurrentcost(mProduct, null);
											if (cost.signum() != 1) {

												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}
												info = info
														+ "Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ mProduct.getValue() + "-" + mProduct.getName();
											}
										}
									}
								}
								String type = proLine.get(2) + "";
								BigDecimal availableQty = Env.ZERO;
								if (type.equals("Bird")) {
									availableQty = getProductList2(AD_Org_ID, M_Locator_ID, productId,
											M_AttributeSetInstance_ID);
								} else {
									availableQty = getProductList2(AD_Org_ID, M_Locator_ID, productId, 0);
								}

								if (availableQty.compareTo(consumeQty) < 0) {
									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
									MProduct product = new MProduct(Env.getCtx(), productId, null);
									info = info + "\nError: Batch: " + btch.getValue() + ", Product : "
											+ product.getValue() + "-" + product.getName()
											+ " not available in Locator: " + locator.getValue() + " ConsumeQty: "
											+ consumeQty;
									if(M_AttributeSetInstance_ID > 0 && type.equals("Bird") ) {
										info = info + ", M_AttributeSetInstance_ID: "+M_AttributeSetInstance_ID;
									}
								}
							}
							// ============================
							if (errorBatchList.contains(M_Batch_ID))
								continue;
							generateProduction(M_Batch_ID, batch, prevProduct_ID, t_cbfdailydata_ID);
						} else {
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info = info + "\nError: Batch: " + btch.getValue() + ", " + "Consume List not exists.";
						}
						// generateProduction(M_Batch_ID,batch,prevProduct_ID,t_cbfdailydata_ID);
					} else {
						if (!errorBatchList.contains(M_Batch_ID)) {
							errorBatchList.add(M_Batch_ID);
						}
						System.out.println("product Qty not found " + M_Batch_ID);
						info = "Error : Produced Qty not found for batch: " + btch.getValue();
					}
				}
			}
			// }
		} catch (Exception ex) {
			System.out.println(ex.getMessage());
		} finally {
			if (runIDs.size() > 0) {
				runIDs.clear();
			}
		}
		if (completedID.length() > 0) {
			completedID = completedID.substring(0, completedID.length() - 1);
		}
		info = info + "\n" + completedID;
		return info;
	}

	private void getOrgAndLoc(int M_Batch_ID) {

		String sql = " select AD_Org_ID,M_Locator_ID from M_BatchLine where M_batch_ID= " + M_Batch_ID + ""
				+ " and moveproducttype ='Bird' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				AD_Org_ID = rs.getInt(1);
				M_Locator_ID = rs.getInt(2);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private void executeQueryFeedMove(int m_Batch_ID, String batch) {

		// feedList.clear();
		String sql = " select M_Product_ID,M_BatchLine_ID,pcode " + " from M_BatchLine where M_batch_ID= " + m_Batch_ID
				+ " and moveproducttype= 'Feed' ";// not in('Bird','Vaccine','Medicine') ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));// M_Product_ID
				line.add(rs.getInt(2));// M_BatchLine_ID
				line.add(rs.getString(3));// pcode
				feedList.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	private int executeQueryFromBatch(int M_Batch_ID, BigDecimal mortality) {

		int M_Product_ID = 0;

		String sql = " SELECT (case when Last_ProducedProduct_ID>0 then Last_ProducedProduct_ID else M_Product_ID end) , movementqty,coalesce(mortalityQty,0),M_BatchLine_ID,coalesce(M_AttributeSetInstance_ID,0) " // M_AttributeSetInstanceTo_ID
																																																						// "
				+ " , coalesce(convertqty,0), coalesce(QtyOnHand,0) " + " FROM " + " M_BatchLine b " + " WHERE "// b.isclosed
																												// = 'N'
																												// "
				// + " AND"
				+ "  M_Batch_ID = " + M_Batch_ID + " AND moveproducttype = 'Bird' "
				// + " and b.isclosed = 'N' "
				+ " ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				prevProduct_ID = rs.getInt(1);
				m_qty = rs.getBigDecimal(7);// (rs.getBigDecimal(2).subtract(rs.getBigDecimal(3))).subtract(rs.getBigDecimal(6));
				Vector<Object> line2 = new Vector<Object>();
				line2.add(prevProduct_ID);// M_Product_ID
				line2.add(m_qty);// Moveqty
				line2.add("Bird");// producType
				line2.add(rs.getInt(4));// M_BatchLine_ID
				line2.add(mortality);// mortality
				line2.add(rs.getInt(5));// M_AttributeSetInstance_ID
				consumeList.add(line2);
				productQty = m_qty.subtract(mortality);
				M_AttributeSetInstance_ID = rs.getInt(5);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_Product_ID;
	}

	private void getUnProcessBatch() {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		System.out.println(now);
		String sql = " SELECT Distinct M_Batch_ID,value " + " FROM " + " M_Batch b " + " WHERE b.isclosed = 'N' " + " ";
		System.out.println("getBatch::sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				runIDs.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	} // getProducts

	private void executeQueryFromAppData() {

		String sql = " select coalesce(mortality,0),feedCode1, feedCode2,feedCode3, coalesce(feedQty1,0), coalesce(feedQty2,0),coalesce(feedQty3,0),  "// coalesce(starterfeed,0),
																																						// coalesce(growerfeed,0),coalesce(finisherfeed,0),"
				+ " T_CBFDailyData_ID, productiondate,batch, coalesce(transitmortality,0) " + "	from T_CBFDailyData "
				+ "	where processed='N' " + " and  (batch ='" + p_M_Batch_ID + "' or " + p_M_Batch_ID + "=0) "
				+ "	order by batch,T_CBFDailyData_ID ";
		// t_cbfdailydata_id in (1000348, 1000349) "//
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getBigDecimal(1).add(rs.getBigDecimal(11)));// mortality
				line.add(rs.getString(2));// feedCode1
				line.add(rs.getString(3));// feedCode2
				line.add(rs.getString(4));// feedCode3
				line.add(rs.getBigDecimal(5));// sarter
				line.add(rs.getBigDecimal(6));// growerfeed
				line.add(rs.getBigDecimal(7));// finisherfeed
				line.add(rs.getInt(8));// t_cbfdailydata
				line.add(rs.getTimestamp(9)); // productiondate
				line.add(rs.getString(10));// batch

				/*
				 * productiondate =rs.getTimestamp(9);
				 * if(rs.getBigDecimal(1).compareTo(Env.ZERO)==1) { productQty=
				 * productQty.subtract(rs.getBigDecimal(1)); }
				 * 
				 * if(rs.getBigDecimal(5).compareTo(Env.ZERO)==1) { Vector<Object> line2 =new
				 * Vector<Object>(); //line2.add(rs.getInt(7));//M_Product_ID
				 * line2.add(rs.getString(2));//pcode line2.add(rs.getBigDecimal(5));//qty
				 * line2.add("Feed"); consumeList.add(line2); }
				 * if(rs.getBigDecimal(6).compareTo(Env.ZERO)==1) { Vector<Object> line3 =new
				 * Vector<Object>(); //line3.add(rs.getInt(8));//M_Product_ID
				 * line3.add(rs.getString(3));//pcode line3.add(rs.getBigDecimal(6));//qty
				 * line3.add("Feed"); consumeList.add(line3); }
				 * if(rs.getBigDecimal(7).compareTo(Env.ZERO)==1) { Vector<Object> line4 =new
				 * Vector<Object>(); //line4.add(rs.getInt(8));//M_Product_ID
				 * line4.add(rs.getString(4));//pcode line4.add(rs.getBigDecimal(7));//qty
				 * line4.add("Feed"); consumeList.add(line4); }
				 */
				datafromApp.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// productQty = productionQty;
		System.out.println(datafromApp);

	}

	private void executeQueryDailyMove(int M_Batch_ID, String batch) {
		productiondate = Util.removeTime(productiondate);
		String sql = null;

		if (batch != null && M_Batch_ID > 0) {
			sql = " select max(M_Product_ID) , max(moveproducttype),sum(qtyonhand), 0 "
					+ " from M_BatchLine where M_batch_ID= " + M_Batch_ID
					+ " and moveproducttype in('Vaccine','Medicine','Chemical','Disinfectant','MFG Products' ,'Antibiotic' ) " +
					// " and moveproducttype in('Vaccine','Medicine','Chemical' ) " +

					" group by M_Product_ID having sum(qtyonhand )>0 ";

			/*
			 * " select M_Product_ID, moveproducttype,qtyonhand ,M_BatchLine_ID " +
			 * " from M_BatchLine where M_batch_ID="+M_Batch_ID+" and qtyonhand >0 "//
			 * +" and movementdate= '"+productiondate+"'" +
			 * " and moveproducttype in('Vaccine','Medicine','Chemical','Disinfectant' ) ";
			 */
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));// M_Product_ID
					line.add(rs.getBigDecimal(3));// Moveqty
					line.add(rs.getString(2));// producType
					line.add(rs.getInt(4));// M_BatchLine_ID
					consumeList.add(line);
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}

		// productQty = productionQty;
		System.out.println(consumeList);

	}

	public void dispose() {

		if (datafromMove.size() > 0) {
			datafromMove.clear();
		}
		productQty = Env.ZERO;
		runID = null;
		prevProduct_ID = 0;
		productiondate = null;
		if (isProductionOrderCreated.size() > 0) {
			isProductionOrderCreated.clear();
		}
		m_qty = Env.ZERO;
		productinPlanId_str = "";
		M_AttributeSetInstance_ID = 0;
		if (consumeList.size() > 0) {
			consumeList.clear();
		}
		if (feedList.size() > 0) {
			feedList.clear();
		}

		M_AttributeSetInstanceTo_ID = 0;
		last_produced_product_ID = 0;
	}

	private String isAvailableProducts(int M_Product_ID, Timestamp Date) throws Exception {
		String shortage_msg = "";
		String sql = null;

		MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
		String productValue = product.getValue();
		String prodName = product.getName();

		sql = "	SELECT product " + " from(SELECT r.ad_client_id, r.ad_org_id,mp.m_product_id, mp.value product, "
				+ " coalesce(round(sum(i.movementqty),4), 0) as movementqty, " + " mp.name as pname " + " FROM T_Run r "
				+ " JOIN T_RunIngredient i on (r.t_run_id = i.t_run_id) "
				+ " JOIN M_Product mp on (i.m_product_id = mp.m_product_id) " + " WHERE r.processed='N' "
				+ " and r.T_Run_ID in (" + runID + ") "
				+ " group by r.ad_client_id, r.ad_org_id, r.type, mp.m_product_id, mp.value) "
				+ " as plc where plc.movementqty > " + " (select coalesce(round(sum(s.qtyonhand),4), 0) " +
				// " from m_storage s "+ //Ayesha
				" from M_StorageOnHand s " + " where s.m_locator_id in(select m_locator_id from m_locator l "
				+ " where l.ad_org_id = plc.ad_org_id and l.value like '%RawMaterials') "
				+ " and s.m_product_id = plc.m_product_id and s.qtyonhand <> 0) " + " or plc.movementqty > "
				+ " (select coalesce(round(sum(mc.currentqty),4), 0) as currentqty " + " from m_cost mc "
				+ " where mc.ad_client_id = 1000000 and mc.ad_org_id = plc.ad_org_id and "
				+ " mc.m_product_id = plc.m_product_id and mc.m_costelement_id = 1000001) " + " order by product" + " ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();

			int k = 0;
			while (rs.next()) {
				if (k == 0)
					shortage_msg = "Shortage ProductList For " + prodName + " AND Date " + Date + ": ";
				shortage_msg = shortage_msg + rs.getString(1) + ",";
				k = 1;
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return shortage_msg;
	}

	ArrayList issueData1 = new ArrayList();

	/**************************************************************************
	 * Generate Production
	 */
	private void generateProduction(int M_Batch_ID, String batch, int prevProduct_ID, int t_cbfdailydata_ID) {
		int M_Production_ID = 0;
		Boolean isCommit = true; // =====Added by shusmita on 2020-07-03
		CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
		try {
			boolean isProductionCreated = false;
			MProduction mp = null;
			int productionPlanLine = 0;
			MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, null);

			String trxName = Trx.createTrxName("CBFProduction");
			trx = Trx.get(trxName, true);
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());

			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
			MAcctSchema as = acctschemas[0];

			if (trx.isActive()) {
				int PP_Order_ID = 0;
				MPPOrder order = null;
				MProduct product1 = new MProduct(Env.getCtx(), prevProduct_ID, trx.getTrxName());
				String productName = product1.getValue();
				String newName = "";
				newName = getNewName(productName, false);

				MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", trx.getTrxName());

				if (productList != null && productList.length > 0) {
					MProduct mProduct = productList[0];
					int M_Product_ID = mProduct.getM_Product_ID();

					// ==========create PO
					if (mProduct.get_ID() > 1) {
						String costingMethod = mProduct.getCostingMethod(as);
						if (costingMethod == null) {
							isCommit = false;// =====Added by shusmita on 2020-07-03
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info = info + "No Costing Method For Product: " + mProduct.getValue() + "-"
									+ mProduct.getName();
						}
						if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
							isCommit = false;// =====Added by shusmita on 2020-07-03
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info = info + "COSTINGMETHOD_StandardCosting Mandatory For Product: " + mProduct.getValue()
									+ "-" + mProduct.getName();
						}
						int M_AttributeSet_ID = mProduct.getM_AttributeSet_ID();
						if (M_AttributeSet_ID < 1) {
							isCommit = false;// =====Added by shusmita on 2020-07-03
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
							info = info + "M_AttributeSet_ID setup Not Found For Product: " + mProduct.getValue() + "-"
									+ mProduct.getName() + " <br> Please contact with IT dept.";
						}
						if (mProduct != null && mProduct.get_ID() > 1 && mProduct.isItem()) {
							BigDecimal cost = getCurrentcost(mProduct, null);
							if (cost.signum() != 1) {

								isCommit = false;// =====Added by shusmita on 2020-07-03
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}
								info = info + "Product Standard Cost (Cost Element=Material) Not found. Product: "
										+ mProduct.getValue() + "-" + mProduct.getName();
							}
						}

						int S_Resource_ID = 0;
						if (S_Resource_ID == 0)
							S_Resource_ID = get_S_Resource_ID(AD_Org_ID, M_Product_ID);

						MPPProductPlanning m_product_planning = null;
						m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID,
								mProduct.getM_Product_ID(), trx.getTrxName());
						if (m_product_planning == null) {
							info = "MRP Error while Checking For <br>Product (" + mProduct.getValue() + ") "
									+ mProduct.getName() + ". Product Planning Not Found";
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
						if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
							info = " Product Planning BOM Formula Not Found For <br>Product (" + mProduct.getValue()
									+ ") " + mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}

						}
						if (m_product_planning.getAD_Workflow_ID() <= 0) {
							info = " Product Planning Workflow Not Found For <br>Product (" + mProduct.getValue() + ") "
									+ mProduct.getName();

							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
						MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),
								get_TrxName());
						if (!wf.isValid()) {
							info = " Product Workflow Not Valid For <br>Product (" + mProduct.getValue() + ") "
									+ mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
						if (m_product_planning.getPlanner_ID() <= 0) {
							info = " Product Planning Planner Not Found For <br>Product (" + mProduct.getValue() + ") "
									+ mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
						/*
						 * if(m_product_planning.getM_Warehouse_ID() <= 0) { isCommit=false; info =
						 * " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.
						 * getValue()+") "+product.getName(); return 0; }
						 */
						if (m_product_planning.getS_Resource_ID() <= 0) {
							info = " Product Planning getS_Resource_ID Not Found For <br>Product ("
									+ mProduct.getValue() + ") " + mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
						if (m_product_planning.getOrder_Policy() == null) {
							info = " Product Planning Order_Policy Not Fond For <br>Product (" + mProduct.getValue()
									+ ") " + mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}

						}
						if (!m_product_planning.getOrder_Policy()
								.equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
							info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("
									+ mProduct.getValue() + ") " + mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}

						}
						BigDecimal Order_Qty = productQty;// m_qty;
						if (Order_Qty.compareTo(Env.ZERO) != 1) {
							info = " Product Planning OrderQty Should be Grater than Zero" + "For <br>Product ("
									+ mProduct.getValue() + ") " + mProduct.getName();
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}

						}

					}
					// Rifat End

					// =============create PO

					if (isCommit) {

						last_produced_product_ID = M_Product_ID;

						if (M_AttributeSetInstanceTo_ID <= 0) {
							MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
									M_AttributeSetInstance_ID, trx.getTrxName());
							M_AttributeSetInstanceTo_ID = getAttribSetInstanceId(last_produced_product_ID,
									attr.getDescription(), trx.getTrxName(), M_AttributeSetInstance_ID, productiondate);
						}

						if (M_AttributeSetInstanceTo_ID <= 0 && mProduct.getM_AttributeSet_ID() > 0) {
							info = info + "Error :Not Saved Attribute";
							isCommit = false;
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}

						if (M_AttributeSetInstanceTo_ID > 0 && isCommit) {

							last_M_AttributeSetInstance_ID = M_AttributeSetInstanceTo_ID;

							PP_Order_ID = crt.createPPOrder(trx.getTrxName(), M_Product_ID, AD_Org_ID,
									loc.getM_Warehouse_ID(), 0, productQty, productiondate, M_Locator_ID);
							if (PP_Order_ID <= 0) {
								info = info + "Error :Not Saved Production";
								isCommit = false;
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}
							} else {
								order = new MPPOrder(Env.getCtx(), PP_Order_ID, trx.getTrxName());
								order.setM_Batch_ID(M_Batch_ID);
								if (!order.save()) {
									info = info + "Error :Not Saved Production";
									isCommit = false;
									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								}
							}
						}
					}

					// end

					/*
					 * //======================== mp=new
					 * MProduction(Env.getCtx(),M_Production_ID,trx.getTrxName()); // 18 Oct 10
					 * String productionName="ContractBroilerFarmProduction-"+productiondate;
					 * mp.setName(productionName); mp.setMovementDate(productiondate);
					 * mp.setIsCreated(true); mp.setAD_Org_ID(AD_Org_ID);
					 * mp.setM_Batch_ID(M_Batch_ID); boolean isSaveProduction=mp.save();
					 * M_Production_ID=mp.getM_Production_ID(); isProductionCreated=true;
					 * //info=info+M_Production_ID+"["+productionName+"]\n"; //Muntasim 21 may 09
					 * if(!isSaveProduction) { info=info+"Error :Not Saved Production";
					 * isCommit=false; } else { mp.setDescription(M_Production_ID+"["+
					 * productionName+"] || T_cbfdailydata_ID = "+t_cbfdailydata_ID);
					 * if(!mp.save()){ info=info+"Error :Not Saved Production"; isCommit=false;
					 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
					 * } } isProductionOrderCreated.put(productiondate, mp);
					 * 
					 * //plan int Line=0; int M_ProductionPlan_ID=0; int lineCount = 0; if(
					 * M_Production_ID >0 && isCommit && (m_qty.compareTo(Env.ZERO)==1) ) {
					 * 
					 * MProductionPlan mprodPlan = new MProductionPlan
					 * (Env.getCtx(),M_ProductionPlan_ID,trx.getTrxName());// 18 Oct 10
					 * mprodPlan.setM_Production_ID(M_Production_ID);
					 * mprodPlan.setM_Product_ID(M_Product_ID);
					 * mprodPlan.setM_Locator_ID(M_Locator_ID);
					 * mprodPlan.setProductionQty(productQty); mprodPlan.setAD_Org_ID(AD_Org_ID);
					 * productionPlanLine=productionPlanLine+10;
					 * mprodPlan.setLine(productionPlanLine); boolean
					 * isSaveProductionPlan=mprodPlan.save();
					 * 
					 * if(isSaveProductionPlan ==false) { isCommit =false;
					 * info=info+"Error :Not Saved ProductionPlan"; }else {
					 * M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
					 * last_produced_product_ID= M_Product_ID;
					 * 
					 * if(M_AttributeSetInstanceTo_ID <=0) { MAttributeSetInstance attr =new
					 * MAttributeSetInstance(Env.getCtx(), M_AttributeSetInstance_ID,
					 * trx.getTrxName());
					 * M_AttributeSetInstanceTo_ID=getAttribSetInstanceId(last_produced_product_ID,
					 * attr.getDescription(),trx.getTrxName()); }
					 * 
					 * int M_ProductionLine_ID=0; MProductionLine mprodLine = new MProductionLine
					 * (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName());// 18 Oct 10
					 * mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
					 * mprodLine.setM_Product_ID(M_Product_ID);
					 * mprodLine.setM_Locator_ID(M_Locator_ID);
					 * mprodLine.setMovementQty(productQty); mprodLine.setProcessed(false);
					 * mprodLine.setAD_Org_ID(AD_Org_ID);
					 * mprodLine.setDescription("M_Production_ID="+M_Production_ID);//Muntasim 21
					 * May 09 mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
					 * Line=Line+100; mprodLine.setLine(Line); if (mprodLine.save()) { lineCount++;
					 * System.out.println(mprodLine.getMovementQty());
					 * last_M_AttributeSetInstance_ID = M_AttributeSetInstanceTo_ID; } else{
					 * info=info+"Error :Not Saved ProductionLine"; isCommit=false;
					 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
					 * } } }
					 */

					// consumeList
					ArrayList issueshedOther = new ArrayList();
					issueData1.clear();
					for (int i = 0; i < consumeList.size() && isCommit && PP_Order_ID > 0; i++) {

						Vector productLine = (Vector) consumeList.get(i);
						BigDecimal availableQty = (BigDecimal) productLine.get(1);

						// ============
						int batchLine_ID = 0;
						BigDecimal mortality = Env.ZERO;
						String type = productLine.get(2) + "";
						int productId = Integer.valueOf(productLine.get(0) + "").intValue();

						MProduct product = new MProduct(Env.getCtx(), productId, trx.getTrxName());

						// ==============issue list
						if (type.equals("Bird")) {
							Vector<Object> pline = new Vector<Object>();
							pline.add(productId);
							pline.add(availableQty);
							pline.add(M_AttributeSetInstance_ID);
							issueData1.add(pline);
							// end
						} else {
							
							//=============attribute from batch or storage
							/*
							Vector<Object> pline = new Vector<Object>();
							pline.add(productId);
							pline.add(availableQty);
							*/
							
							String costingMethod_issue = product.getCostingMethod(as);
							if (costingMethod_issue == null) {

								isCommit = false;
								System.out.println("costing method not found for product: " + product.getValue() + "-"
										+ product.getName());
								info = info + "costing method not found for product: " + product.getValue() + "-"
										+ product.getName();
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}
							}
							if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod_issue)) {

								BigDecimal remqty = availableQty;
								BigDecimal movqty = Env.ZERO;
								Boolean isEnter = true;
								ArrayList attributeset = product_AttributeIns_ID(productId, M_Locator_ID,AD_Org_ID,M_Batch_ID);

								if (attributeset.size() < 1) {
									isCommit = false;
									info = "AttributesetInstance Inventory Not avilable. Product: " + product.getValue()
											+ "-" + product.getName();
									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								}
								for (int j = 0; (j < attributeset.size()) && (isEnter == true); j++) {
									Vector attribute_set = (Vector) attributeset.get(j);
									BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
									int M_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
									if (remqty.compareTo(lineqty) == 1) {
										isEnter = true;
										movqty = lineqty;
										remqty = remqty.subtract(lineqty);
										Vector line1 = new Vector();
										line1.add(productId);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);

										issueshedOther.add(line1);

									} else {
										isEnter = false;
										movqty = remqty;
										remqty = Env.ZERO;
										Vector line1 = new Vector();
										line1.add(productId);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);

										issueshedOther.add(line1);// continue; // avg issue product sholud be Internal
																	// Use as Factory OH
									} //
									//===============update batch line
									int slno = (Integer) attribute_set.get(2);
									
									if(slno == 1) {// i.e. batchline
										// update feedQty
										if (type.equals("Feed") && isCommit) {

											BigDecimal consumeQty = Env.ZERO;
											boolean isExist = true;

											batchLine_ID = getBatchlineIDAttr(M_Batch_ID, productId,M_AttributeSetInstance_ID);

											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("mortality not updated for bird");
												//info = info + " mortality not updated for bird ";
												info =info+ "Feed line in batch Not avilable. Product: " + product.getValue()
												+ "-" + product.getName();
												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												consumeQty = line.getQtyOnHand();

												consumeQty = consumeQty.subtract(movqty); //availableQty

												line.setQtyOnHand(consumeQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("feed qty not updated for " + product.getValue());
													info = info + " feed qty not updated for bird " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}

											/*
											 * for (int m=0;m<feedList.size();m++) { Vector productLine2
											 * =(Vector)feedList.get(m); int feedproductId=
											 * Integer.valueOf(productLine2.get(0)+"").intValue();
											 * 
											 * MProduct feedproduct = new MProduct(Env.getCtx(),feedproductId,null);
											 * 
											 * if(feedproduct.getValue().equals(product.getValue()) ) { batchLine_ID=
											 * Integer.valueOf(productLine2.get(1)+"").intValue(); X_M_BatchLine line = new
											 * X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName()); consumeQty=
											 * line.getQtyOnHand();
											 * 
											 * 
											 * if(consumeQty.compareTo(Env.ZERO)==1) {
											 * consumeQty=consumeQty.subtract(availableQty); }else {
											 * consumeQty=line.getMovementQty().subtract(availableQty); }
											 * 
											 * line.setQtyOnHand(consumeQty); if(!line.save()) { isCommit=false;
											 * System.out.println("feed qty not updated for "+product.getValue());
											 * info=info+" feed qty not updated for bird "+product.getValue();
											 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
											 * } break; }
											 * 
											 * }
											 */

										}
										if ((type.equals("Vaccine") || type.equals("Medicine") || type.equals("Chemical")
												|| type.equals("Disinfectant") 
												|| type.equals("Antibiotic") 
												|| type.equals("MFG Products")    ) && isCommit) {

											// batchLine_ID= Integer.valueOf(productLine.get(3)+"").intValue();
											batchLine_ID = getBatchlineIDAttr(M_Batch_ID, productId,M_AttributeSetInstance_ID);
											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("others qty not updated for product " + product.getValue());
												info = info + " others qty not updated for product  " + product.getValue();
												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												BigDecimal cQty = line.getQtyOnHand();
												cQty = cQty.subtract(movqty);

												line.setQtyOnHand(cQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("others qty not updated for product " + product.getValue());
													info = info + " others qty not updated for product " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}
										}
									}else { //storage
										// update feedQty
										if (type.equals("Feed") && isCommit) {

											BigDecimal consumeQty = Env.ZERO;
											boolean isExist = true;

											batchLine_ID = getBatchlineID(M_Batch_ID, productId);

											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("mortality not updated for bird");
												//info = info + " mortality not updated for bird ";
												info = info + " Feed line in batch not found for product " + product.getValue();

												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												consumeQty = line.getQtyOnHand();

												consumeQty = consumeQty.subtract(movqty);

												line.setQtyOnHand(consumeQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("feed qty not updated for " + product.getValue());
													info = info + " feed qty not updated for bird " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}

											/*
											 * for (int m=0;m<feedList.size();m++) { Vector productLine2
											 * =(Vector)feedList.get(m); int feedproductId=
											 * Integer.valueOf(productLine2.get(0)+"").intValue();
											 * 
											 * MProduct feedproduct = new MProduct(Env.getCtx(),feedproductId,null);
											 * 
											 * if(feedproduct.getValue().equals(product.getValue()) ) { batchLine_ID=
											 * Integer.valueOf(productLine2.get(1)+"").intValue(); X_M_BatchLine line = new
											 * X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName()); consumeQty=
											 * line.getQtyOnHand();
											 * 
											 * 
											 * if(consumeQty.compareTo(Env.ZERO)==1) {
											 * consumeQty=consumeQty.subtract(availableQty); }else {
											 * consumeQty=line.getMovementQty().subtract(availableQty); }
											 * 
											 * line.setQtyOnHand(consumeQty); if(!line.save()) { isCommit=false;
											 * System.out.println("feed qty not updated for "+product.getValue());
											 * info=info+" feed qty not updated for bird "+product.getValue();
											 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
											 * } break; }
											 * 
											 * }
											 */

										}
										if ((type.equals("Vaccine") || type.equals("Medicine") || type.equals("Chemical")
												|| type.equals("Disinfectant") 
												|| type.equals("Antibiotic")
												|| type.equals("MFG Products")    ) && isCommit) {

											// batchLine_ID= Integer.valueOf(productLine.get(3)+"").intValue();
											batchLine_ID = getBatchlineID(M_Batch_ID, productId);
											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("others qty not updated for product " + product.getValue());
												info = info + " others qty not updated for product  " + product.getValue();
												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												BigDecimal cQty = line.getQtyOnHand();
												cQty = cQty.subtract(movqty);

												line.setQtyOnHand(cQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("others qty not updated for product " + product.getValue());
													info = info + " others qty not updated for product " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}
										}
									}					
									//=================================
								}

								// continue; // avg issue product sholud be Internal Use as Factory OH
							} else {
								
								
								//==============pick attribute from batch and storage
								BigDecimal remqty = availableQty;
								BigDecimal movqty = Env.ZERO;
								Boolean isEnter = true;
								
								ArrayList attributeset = product_AttributeIns_ID(productId, M_Locator_ID,AD_Org_ID,M_Batch_ID);

								if (attributeset.size() < 1) {
									isCommit = false;
									info = "AttributesetInstance Inventory Not avilable. Product: " + product.getValue()
											+ "-" + product.getName();
									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								}
								for (int j = 0; (j < attributeset.size()) && (isEnter == true); j++) {
									Vector attribute_set = (Vector) attributeset.get(j);
									BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
									int M_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
									if (remqty.compareTo(lineqty) == 1) {
										isEnter = true;
										movqty = lineqty;
										remqty = remqty.subtract(lineqty);
										Vector line1 = new Vector();
										line1.add(productId);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);

										issueData1.add(line1);

									} else {
										isEnter = false;
										movqty = remqty;
										remqty = Env.ZERO;
										Vector line1 = new Vector();
										line1.add(productId);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);

										issueData1.add(line1);// continue; // avg issue product sholud be Internal
																	// Use as Factory OH
									} //
									//===============update batch line
									int slno = (Integer) attribute_set.get(2);
									
									if(slno == 1) {// i.e. batchline
										// update feedQty
										if (type.equals("Feed") && isCommit) {

											BigDecimal consumeQty = Env.ZERO;
											boolean isExist = true;

											batchLine_ID = getBatchlineIDAttr(M_Batch_ID, productId,M_AttributeSetInstance_ID);

											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("mortality not updated for bird");
												//info = info + " mortality not updated for bird ";
												info = info + " Feed line in batch not found for product " + product.getValue();

												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												consumeQty = line.getQtyOnHand();

												consumeQty = consumeQty.subtract(movqty);

												line.setQtyOnHand(consumeQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("feed qty not updated for " + product.getValue());
													info = info + " feed qty not updated for bird " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}

											/*
											 * for (int m=0;m<feedList.size();m++) { Vector productLine2
											 * =(Vector)feedList.get(m); int feedproductId=
											 * Integer.valueOf(productLine2.get(0)+"").intValue();
											 * 
											 * MProduct feedproduct = new MProduct(Env.getCtx(),feedproductId,null);
											 * 
											 * if(feedproduct.getValue().equals(product.getValue()) ) { batchLine_ID=
											 * Integer.valueOf(productLine2.get(1)+"").intValue(); X_M_BatchLine line = new
											 * X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName()); consumeQty=
											 * line.getQtyOnHand();
											 * 
											 * 
											 * if(consumeQty.compareTo(Env.ZERO)==1) {
											 * consumeQty=consumeQty.subtract(availableQty); }else {
											 * consumeQty=line.getMovementQty().subtract(availableQty); }
											 * 
											 * line.setQtyOnHand(consumeQty); if(!line.save()) { isCommit=false;
											 * System.out.println("feed qty not updated for "+product.getValue());
											 * info=info+" feed qty not updated for bird "+product.getValue();
											 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
											 * } break; }
											 * 
											 * }
											 */

										}
										if ((type.equals("Vaccine") || type.equals("Medicine") || type.equals("Chemical")
												|| type.equals("Disinfectant") 
												|| type.equals("Antibiotic")
												|| type.equals("MFG Products")    ) && isCommit) {

											// batchLine_ID= Integer.valueOf(productLine.get(3)+"").intValue();
											batchLine_ID = getBatchlineIDAttr(M_Batch_ID, productId,M_AttributeSetInstance_ID);
											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("others qty not updated for product " + product.getValue());
												info = info + " others qty not updated for product  " + product.getValue();
												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												BigDecimal cQty = line.getQtyOnHand();
												cQty = cQty.subtract(movqty);

												line.setQtyOnHand(cQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("others qty not updated for product " + product.getValue());
													info = info + " others qty not updated for product " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}
										}
									}else { //storage
										// update feedQty
										if (type.equals("Feed") && isCommit) {

											BigDecimal consumeQty = Env.ZERO;
											boolean isExist = true;

											batchLine_ID = getBatchlineID(M_Batch_ID, productId);

											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("mortality not updated for bird");
											//	info = info + " mortality not updated for bird ";
												info = info + " Feed line in batch not found for product " + product.getValue();

												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												consumeQty = line.getQtyOnHand();

												consumeQty = consumeQty.subtract(movqty);

												line.setQtyOnHand(consumeQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("feed qty not updated for " + product.getValue());
													info = info + " feed qty not updated for bird " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}

											/*
											 * for (int m=0;m<feedList.size();m++) { Vector productLine2
											 * =(Vector)feedList.get(m); int feedproductId=
											 * Integer.valueOf(productLine2.get(0)+"").intValue();
											 * 
											 * MProduct feedproduct = new MProduct(Env.getCtx(),feedproductId,null);
											 * 
											 * if(feedproduct.getValue().equals(product.getValue()) ) { batchLine_ID=
											 * Integer.valueOf(productLine2.get(1)+"").intValue(); X_M_BatchLine line = new
											 * X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName()); consumeQty=
											 * line.getQtyOnHand();
											 * 
											 * 
											 * if(consumeQty.compareTo(Env.ZERO)==1) {
											 * consumeQty=consumeQty.subtract(availableQty); }else {
											 * consumeQty=line.getMovementQty().subtract(availableQty); }
											 * 
											 * line.setQtyOnHand(consumeQty); if(!line.save()) { isCommit=false;
											 * System.out.println("feed qty not updated for "+product.getValue());
											 * info=info+" feed qty not updated for bird "+product.getValue();
											 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
											 * } break; }
											 * 
											 * }
											 */

										}
										if ((type.equals("Vaccine") || type.equals("Medicine") || type.equals("Chemical")
												|| type.equals("Disinfectant") 
												|| type.equals("Antibiotic")
												|| type.equals("MFG Products")    ) && isCommit) {

											// batchLine_ID= Integer.valueOf(productLine.get(3)+"").intValue();
											batchLine_ID = getBatchlineID(M_Batch_ID, productId);
											if (batchLine_ID <= 0) {
												isCommit = false;
												System.out.println("others qty not updated for product " + product.getValue());
												info = info + " others qty not updated for product  " + product.getValue();
												if (!errorBatchList.contains(M_Batch_ID)) {
													errorBatchList.add(M_Batch_ID);
												}

											} else {
												X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
												BigDecimal cQty = line.getQtyOnHand();
												cQty = cQty.subtract(movqty);

												line.setQtyOnHand(cQty);
												if (!line.save()) {
													isCommit = false;
													System.out.println("others qty not updated for product " + product.getValue());
													info = info + " others qty not updated for product " + product.getValue();
													if (!errorBatchList.contains(M_Batch_ID)) {
														errorBatchList.add(M_Batch_ID);
													}
												}
											}
										}
									}					
									//=================================
								}																
								//issueData1.add(pline);
							}

							/*
							 * Vector<Object> pline = new Vector<Object>(); pline.add(productId);
							 * pline.add(availableQty); //pline.add(M_AttributeSetInstance_ID);
							 * issueData1.add(pline);
							 */
						}

						/*
						 * MProductionLine mprodLine = new MProductionLine (Env.getCtx(),0,
						 * trx.getTrxName());//14 Oct 10
						 * mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						 * mprodLine.setM_Product_ID(productId);
						 * mprodLine.setM_Locator_ID(M_Locator_ID);
						 * 
						 * mprodLine.setMovementQty(availableQty.negate());
						 * mprodLine.setProcessed(false); mprodLine.setAD_Org_ID(AD_Org_ID);
						 * mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21
						 * June 09
						 * 
						 * if(product.getM_AttributeSet_ID()>1) {
						 * mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID); }else {
						 * mprodLine.setM_AttributeSetInstance_ID(0); }
						 * 
						 * Line=Line+100; mprodLine.setLine(Line); if (mprodLine.save()) { lineCount++;
						 * } else { isCommit=false; System.out.println("Line not saved mprodLine");
						 * info=info+"Error :Not Saved mprodLine bom";
						 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
						 * }
						 */
						// ============update mortality
						if (productLine.size() > 3 && type.equals("Bird") && isCommit) {
							batchLine_ID = Integer.valueOf(productLine.get(3) + "").intValue();

							if (batchLine_ID <= 0) {
								isCommit = false;
								System.out.println("mortality not updated for bird");
								info = info + " mortality not updated for bird; Bird line not found. ";
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}

							} else {

								mortality = (BigDecimal) productLine.get(4);
								X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());

								line.setLast_ProducedProduct_ID(last_produced_product_ID);
								line.setM_AttributeSetInstance_ID(last_M_AttributeSetInstance_ID);
								BigDecimal existingQty = line.getQtyOnHand();// line.getMovementQty().subtract(line.getConvertQty());
								line.setQtyOnHand(existingQty.subtract(mortality));

								mortality = mortality.add(line.getMortalityQty());
								line.setMortalityQty(mortality);

								System.out.println("final qty: " + line.getQtyOnHand());

								if (!line.save()) {
									isCommit = false;
									System.out.println("mortality not updated for bird");
									info = info + " mortality not updated for bird ";
									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								}
							}
						}
						// update feedQty
//						if (type.equals("Feed") && isCommit) {
//
//							BigDecimal consumeQty = Env.ZERO;
//							boolean isExist = true;
//
//							batchLine_ID = getBatchlineID(M_Batch_ID, productId);
//
//							if (batchLine_ID <= 0) {
//								isCommit = false;
//								System.out.println("mortality not updated for bird");
//								info = info + " mortality not updated for bird ";
//								if (!errorBatchList.contains(M_Batch_ID)) {
//									errorBatchList.add(M_Batch_ID);
//								}
//
//							} else {
//								X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
//								consumeQty = line.getQtyOnHand();
//
//								consumeQty = consumeQty.subtract(availableQty);
//
//								line.setQtyOnHand(consumeQty);
//								if (!line.save()) {
//									isCommit = false;
//									System.out.println("feed qty not updated for " + product.getValue());
//									info = info + " feed qty not updated for bird " + product.getValue();
//									if (!errorBatchList.contains(M_Batch_ID)) {
//										errorBatchList.add(M_Batch_ID);
//									}
//								}
//							}
//
//							/*
//							 * for (int m=0;m<feedList.size();m++) { Vector productLine2
//							 * =(Vector)feedList.get(m); int feedproductId=
//							 * Integer.valueOf(productLine2.get(0)+"").intValue();
//							 * 
//							 * MProduct feedproduct = new MProduct(Env.getCtx(),feedproductId,null);
//							 * 
//							 * if(feedproduct.getValue().equals(product.getValue()) ) { batchLine_ID=
//							 * Integer.valueOf(productLine2.get(1)+"").intValue(); X_M_BatchLine line = new
//							 * X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName()); consumeQty=
//							 * line.getQtyOnHand();
//							 * 
//							 * 
//							 * if(consumeQty.compareTo(Env.ZERO)==1) {
//							 * consumeQty=consumeQty.subtract(availableQty); }else {
//							 * consumeQty=line.getMovementQty().subtract(availableQty); }
//							 * 
//							 * line.setQtyOnHand(consumeQty); if(!line.save()) { isCommit=false;
//							 * System.out.println("feed qty not updated for "+product.getValue());
//							 * info=info+" feed qty not updated for bird "+product.getValue();
//							 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
//							 * } break; }
//							 * 
//							 * }
//							 */
//
//						}
//						if ((type.equals("Vaccine") || type.equals("Medicine") || type.equals("Chemical")
//								|| type.equals("Disinfectant") || type.equals("MFG Products")    ) && isCommit) {
//
//							// batchLine_ID= Integer.valueOf(productLine.get(3)+"").intValue();
//							batchLine_ID = getBatchlineID(M_Batch_ID, productId);
//							if (batchLine_ID <= 0) {
//								isCommit = false;
//								System.out.println("others qty not updated for product " + product.getValue());
//								info = info + " others qty not updated for product  " + product.getValue();
//								if (!errorBatchList.contains(M_Batch_ID)) {
//									errorBatchList.add(M_Batch_ID);
//								}
//
//							} else {
//								X_M_BatchLine line = new X_M_BatchLine(Env.getCtx(), batchLine_ID, trx.getTrxName());
//								BigDecimal cQty = line.getQtyOnHand();
//								cQty = cQty.subtract(availableQty);
//
//								line.setQtyOnHand(cQty);
//								if (!line.save()) {
//									isCommit = false;
//									System.out.println("others qty not updated for product " + product.getValue());
//									info = info + " others qty not updated for product " + product.getValue();
//									if (!errorBatchList.contains(M_Batch_ID)) {
//										errorBatchList.add(M_Batch_ID);
//									}
//								}
//							}
//						}

					}

					/*
					 * =====OverHead
					 * 
					 * 
					 * if(OverHeadamt.compareTo(Env.ZERO)==1 ){ //MProductionLine mprodLine = new
					 * MProductionLine (Env.getCtx(),M_ProductionLine_ID,null); MProductionLine
					 * mprodLine = new MProductionLine (Env.getCtx(),0,trx.getTrxName());// 18 Oct
					 * 10 mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
					 * mprodLine.setM_Product_ID(OverHeadCharge_ID);
					 * mprodLine.setM_Locator_ID(M_Locator_ID);
					 * mprodLine.setMovementQty(OverHeadamt.negate());//Per qty rate must be 1TK.
					 * mprodLine.setProcessed(false); mprodLine.setAD_Org_ID(AD_Org_ID);
					 * mprodLine.setDescription("OverHead For CBF");
					 * mprodLine.setM_AttributeSetInstance_ID(0); Line=Line+100;
					 * mprodLine.setLine(Line); if (mprodLine.save()) { lineCount++;
					 * System.out.println(mprodLine.getMovementQty());
					 * 
					 * } else { isCommit=false;
					 * info=info+"OverHead Charge Line not saved . <br>OverHead: "
					 * +OverHeadCharge_ID; } }
					 */

					// ================issue
					if (isCommit && issueData1.size() > 0 && PP_Order_ID > 0) {
						boolean isprocessed = crt.saveIssue2(trx.getTrxName(), order, 0, M_Locator_ID,
								loc.getM_Warehouse_ID(), Env.ZERO, productiondate, issueData1, 0);

						if (isprocessed == false) {
							info = "Product not issued for batch";
							isCommit = false;

							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						} else {

							isprocessed = crt.createReceipt(trx.getTrxName(), order, M_Locator_ID,
									order.getM_Product_ID(), M_AttributeSetInstanceTo_ID, order.getQtyOrdered(),
									productiondate);
							if (isprocessed == false) {
								String lastError = order.getProcessMsg();
								info = info + "MO not completed. " + lastError;
								isCommit = false;
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}
							} else {
								// info=info+"\nManufacturing Order No : "+order.getDocumentNo();
							}
						}
					} else {
						info = info+"issue product not found for batch";
						isCommit = false;

						if (!errorBatchList.contains(M_Batch_ID)) {
							errorBatchList.add(M_Batch_ID);
						}
					}

					// =================internal use
					if (isCommit && issueshedOther.size() > 0) {
						MInventory mInventory = null;
						MLocator locator = new MLocator(Env.getCtx(), M_Locator_ID, null);

						int C_DocType_ID = getInternalUseDocType();
						mInventory = new MInventory(Env.getCtx(), 0, trx.getTrxName());
						mInventory.setAD_Org_ID(AD_Org_ID);
						mInventory.setM_Warehouse_ID(locator.getM_Warehouse_ID());
						mInventory.setMovementDate(productiondate);
						mInventory.setC_DocType_ID(C_DocType_ID);
						// mInventory.setDocAction(mInventory.DOCACTION_Complete);
						mInventory.setIsApproved(true);
						mInventory.set_ValueOfColumn("M_Batch_ID", M_Batch_ID); //mInventory.setM_Batch_ID(M_Batch_ID);
						mInventory.setDescription(
								"System Generate Auto CBF AVG Consumption for MFG.PP_Order_ID:" + PP_Order_ID);
						mInventory.setProcessed(false);
						boolean isSaveSO = mInventory.save();
						int mInventory_ID = mInventory.get_ID();

						if (!isSaveSO) {
							System.out.println("Internal Use not saved");
							isCommit = false;
							info = info + "Internal Use not saved";
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						} else {
							// isInternalUseCreated=true;
							mInventory_ID = mInventory.get_ID();
							info = info + "<br>Internal Use DocumentNo: " + mInventory.getDocumentNo();

						}

						int C_Charge_ID = getChargeID();
						int LineNo = 10;
						int createdLine = 0;
						if (isCommit) {

							for (int i = 0; i < issueshedOther.size() && isCommit; i++) {
								Vector internaluse_ProductLine = (Vector) issueshedOther.get(i);
								MInventoryLine mInventoryLine = null;
								mInventoryLine = new MInventoryLine(Env.getCtx(), 0, get_TrxName()); //mInventoryLine = new MInventoryLine(mInventory);
								mInventoryLine.setM_Inventory_ID(mInventory_ID);
								mInventoryLine.setInventoryType("C");
								mInventoryLine.setAD_Org_ID(AD_Org_ID);
								int Prduct_ID = (int) (internaluse_ProductLine.get(0));
								mInventoryLine.setM_Product_ID(Prduct_ID);
								int m_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
								mInventoryLine.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);
								BigDecimal issueqty = (BigDecimal) (internaluse_ProductLine.get(1));
								mInventoryLine.setQtyInternalUse(issueqty);
								mInventoryLine.setLine(LineNo);
								mInventoryLine.setM_Locator_ID(M_Locator_ID);
								mInventoryLine.setAD_Org_ID(AD_Org_ID);

								mInventoryLine.setC_Charge_ID(C_Charge_ID);
								//
								String descrip = "";
								mInventoryLine.setDescription(descrip);

								mInventoryLine.setProcessed(false);
								boolean isSave_mInventoryLine = mInventoryLine.save();
								if (!isSave_mInventoryLine) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internaluse :"
											+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";

									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								} else {
									LineNo += 10;
									createdLine += 1;
								}

								if (!isSave_mInventoryLine) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internaluse :"
											+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";

									if (!errorBatchList.contains(M_Batch_ID)) {
										errorBatchList.add(M_Batch_ID);
									}
								}
							}
						}
						if (mInventory_ID > 0 && isCommit) {
							mInventory.setDocAction(mInventory.DOCACTION_Complete);
							// isProcessed=false;
							boolean isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
							boolean isSaved = mInventory.save();
							if (!isSaved) {
								isCommit = false;
								info = info + "Not saved Internal Use Document No:" + mInventory.getDocumentNo();
								if (!errorBatchList.contains(M_Batch_ID)) {
									errorBatchList.add(M_Batch_ID);
								}
							}
						} else {
							isCommit = false;
							info = info + "Error";
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						}
					}

					// ========================
					/*
					 * Set entries = isProductionOrderCreated.entrySet(); Iterator it =
					 * entries.iterator(); while (it.hasNext() && isCommit) { Map.Entry entry =
					 * (Map.Entry) it.next(); mp=(MProduction)entry.getValue();
					 * M_Production_ID=mp.getM_Production_ID();
					 * productionOrderIDList.add(""+M_Production_ID);
					 * System.out.println("M_Production_ID:::::::::::::::"+M_Production_ID+mp.
					 * getIsCreated()+" "+trx +" "+get_TrxName()); String retMsg=""; System.out.
					 * println("run process 1 start================================================"
					 * ); KFGProductionProcess productionProcess=new KFGProductionProcess();
					 * retMsg=productionProcess.productionProcess(M_Production_ID, trx);
					 * //System.out.println("retMsg::"+retMsg); if(retMsg !=null &&
					 * !retMsg.equals("OK")) { info=info+"Error:"+retMsg
					 * +"\n Please check inventory. \nProduction order is not complete.Try after solving the error."
					 * ; isCommit = false; // flag off...
					 * 
					 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
					 * } else { mp.setDocStatus("CO");
					 * System.out.println("run "+mp.getDocStatus()+" "); if(!mp.save()) {
					 * info=info+"Error:"+retMsg
					 * +"\n Production is not updated with complete status."; isCommit = false;
					 * if(!errorBatchList.contains(M_Batch_ID)) { errorBatchList.add(M_Batch_ID); }
					 * } } System.out.
					 * println("run process 1 end\n\n\n\n\n\n======================================\n\n\n\n\n\n"
					 * ); }//while end
					 */

					if (isCommit) {
						// ============update processed t_cbfdailydata
						String sql = "Update T_CBFDailyData set Processed= 'Y' " + " Where T_CBFDailyData_ID='"
								+ t_cbfdailydata_ID + "' " + "";
						int no = DB.executeUpdate(sql, trx.getTrxName());
						if (no <= 0) {
							info = info + "Error :Client Not Updated T_CBFDailyData";
							isCommit = false;// =====Added by shusmita on 2020-07-03
							if (!errorBatchList.contains(M_Batch_ID)) {
								errorBatchList.add(M_Batch_ID);
							}
						} else {
							completedID = completedID + order.getDocumentNo() + ",";
						}
					}
				}else {
					info = info + "Error : Produced Product: "+newName+" not found ";
					isCommit = false;// =====Added by shusmita on 2020-07-03
					if (!errorBatchList.contains(M_Batch_ID)) {
						errorBatchList.add(M_Batch_ID);
					}
				}				
				// End Process
				if (errorBatchList.contains(M_Batch_ID)) {
					isCommit = false;
				}

				// =======Added by Shusmita on 2020-07-03
				if (isCommit == true) {
					trx.commit(true);
					isSave = true;

				} else {
					trx.rollback();
					isSave = false;
					if (!errorBatchList.contains(M_Batch_ID)) {
						errorBatchList.add(M_Batch_ID);
					}
				}
				// ====End
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "Transaction: " + trx.getTrxName() + " is unable to Active.Please try again.";
				isSave = false;
				if (!errorBatchList.contains(M_Batch_ID)) {
					errorBatchList.add(M_Batch_ID);
				}
			}

		} catch (Exception ex) {
			errorMsg = ex.getMessage();
			System.out.println("CBF production order exception " + ex.getMessage());
			info = info + "Error :Production id:" + M_Production_ID + " Not Saved.Plese Give entry Again.";
			info = info + "CBF production order exception " + ex.getMessage();
			trx.rollback();
			isSave = false;
			if (!errorBatchList.contains(M_Batch_ID)) {
				errorBatchList.add(M_Batch_ID);
			}

		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
		//////////////////////////////
		dispose();

	}

	private int getBatchlineID(int m_Batch_ID, int m_product_id) {
		int line_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("select m_batchline_id from m_batchline where m_batch_id = " + m_Batch_ID + " and m_product_id = "
				+ m_product_id + " " + " order by qtyonhand desc ");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				line_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return line_ID;

	}
	
	private int getBatchlineIDAttr(int m_Batch_ID, int m_product_id, int attr_ID) {
		int line_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("select m_batchline_id "
				+ "from m_batchline "
				+ "where m_batch_id = " + m_Batch_ID 
				+ " and m_product_id = " + m_product_id 
				+ " and M_AttributeSetInstance_ID= "+ attr_ID
				+ " order by qtyonhand desc ");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				line_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return line_ID;

	}
	private int getProductID(String value) {
		int M_Product_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				"select M_Product_ID from M_Product where value = '" + value + "' AND AD_Client_ID = " + AD_Client_ID);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				M_Product_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_Product_ID;
	}

	private BigDecimal findOverHeadamt(int M_Batch_ID) {
		BigDecimal amt = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("select OverHeadRate from M_Batch where M_Batch_ID = " + M_Batch_ID);
		//System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				amt = rs.getBigDecimal(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return amt;
	}

	private int findOverHead() {
		int product_id = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("select M_Product_ID from M_Product where name='OverHead'");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				product_id = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return product_id;
	}

	/*
	 * get the new product name
	 * 
	 */
	private String getNewName(String productName, boolean isAdult) throws Exception {
		String newProductName = "";
		int subStr2IntVal = 0;
		String subStr1 = "", subStr2 = "", subStr3 = "";
		String paddingString = "";
		try {
			subStr1 = productName.substring(0, 3);
			subStr2 = productName.substring(3, 6);
			// Muntasim code blocked 15 Jan
			// subStr3=productName.substring(6, productName.length());
			subStr2IntVal = Integer.parseInt(subStr2);
			if (isAdult) {
				if (subStr2IntVal > 120)
				// if(subStr2IntVal > 5) //chnaged for testing
				{
					paddingString = "999";
					newProductName = subStr1 + paddingString + subStr3;
				} else {
					newProductName = "youngBird";
				}
			} else {
				if (subStr2IntVal == 999) {
					// paddingString="777";
					// newProductName=subStr1+paddingString+subStr3;
					newProductName = productName;
				} else {
					int nextVal = subStr2IntVal + 1;
					String nextValStr = "" + nextVal;
					char c = '0';
					paddingString = paddingString(nextValStr, 3, c, true);

					// ====for cbf
					String firstDgt = subStr1.substring(0, 1);
					if( !firstDgt.equals("3")) {
						
						subStr1 = "3"+subStr1.substring(1, 3);
					}
					subStr1 = subStr1.substring(0, 2) + "8";										
					newProductName = subStr1 + paddingString + subStr3;
				}
			}

		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return newProductName;
	} // cmd_save

	/**
	 ** pad a string S with a size of N with char C on the left (True) or on the
	 * right(flase)
	 **/
	public synchronized String paddingString(String s, int n, char c, boolean paddingLeft) {
		StringBuffer str = new StringBuffer(s);
		int strLength = str.length();
		if (n > 0 && n > strLength) {
			for (int i = 0; i <= n; i++) {
				if (paddingLeft) {
					if (i < n - strLength)
						str.insert(0, c);
				} else {
					if (i > strLength)
						str.append(c);
				}
			}
		}
		return str.toString();
	}

	// ===============new attribute
	public int getAttribSetInstanceId(int M_Product_ID, String attributesetInstanceFrom, String trxname,
			int M_AttributeSetInstance_ID, Timestamp DateTrx) {

		// ===================================================
		int MAttributeSetInstanceTo_ID = 0;
		MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(), M_AttributeSetInstance_ID,
				trxname);
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, trxname);
		MAttributeInstance mAttributeInstance = null;
		int M_AttributeSet_ID = 0;
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
		int M_ProductBOM_ID = 0;
		StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(), "_");
		int count = 0;
		String flock = "";
		while (st.hasMoreTokens()) {
			if (count == 0) {
				flock = st.nextToken();
				count++;
				break;
			}
		}

		String desc = flock;

		if (MAttributeSetInstanceTo_ID == 0 && mAttributeSet1 != null) {

			if (mAttributeSet1.isGuaranteeDate()) {
				desc = desc + "_" + DateTrx.toString().substring(0, 10);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, trxname);
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet1);
				mAttributeSetInstance1.setGuaranteeDate(DateTrx);
				// mAttributeSetInstance1.save();
				if (mAttributeSetInstance1.save()) {
					MAttributeSetInstanceTo_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
				} else {
					MAttributeSetInstanceTo_ID = 0;
				}

			} else {

				// MAttributeSet mAttributeSet=product.getAttributeSet();
				// VPAttribute1 productAttribute=null;
				if (mAttributeSet1 != null) {
					mAttributeInstance = new MAttributeInstance(ctx, 0, trxname);
					mAttributeInstance.setM_AttributeSetInstance_ID(bproduct.getM_AttributeSetInstance_ID());
				}

				if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways()
						&& mAttributeSet1.isInstanceAttribute()) {
					M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
					if (M_AttributeSet_ID != 0) {
						if (mAttributeInstance != null) {
							MAttributeSetInstanceTo_ID = mAttributeInstance.getM_AttributeSetInstance_ID();
							// System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"attributesetInstanceFromId::"+attributesetInstanceFromId);
							boolean mandatory = mAttributeSet1.isMandatory();
							MAttribute[] attributes = mAttributeSet1.getMAttributes(true);
							boolean isReadOnly = false;
							boolean isUpdateable = true;
							MPAttributeLookup lookup = null;
							// lookup=new MPAttributeLookup(ctx,m_WindowNo);
							// int x=Integer.parseInt(attributesetInstanceFromId);

							// here the new M_AttributeSetInstance_ID is seted as M_AttributeSetInstance
							// copied from its product M_AttributeSetInstance
							Vector v = asiList(M_AttributeSet_ID, MAttributeSetInstanceTo_ID);
							System.out.println("v:::" + v);
							desc = (String) v.get(0);
							ArrayList vList = (ArrayList) v.get(1);

							mAttributeSetInstance = new MAttributeSetInstance(ctx, 0, trxname);
							mAttributeSetInstance.setDescription(desc);
							mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
							// mAttributeSetInstance.save();
							// MAttributeSetInstanceTo_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();
							if (mAttributeSetInstance.save())
								MAttributeSetInstanceTo_ID = mAttributeSetInstance.getM_AttributeSetInstance_ID();
							else
								MAttributeSetInstanceTo_ID = 0;

							for (int z = 0; z < vList.size() && MAttributeSetInstanceTo_ID > 0; z++) {
								Vector v1 = (Vector) vList.get(z);
								String m_attribute_id_str = (String) v1.get(0);
								String isActive = (String) v1.get(1);
								String m_attributevalue_id = (String) v1.get(2);
								String value = (String) v1.get(3);
								if (value == null) {
									value = "";
								}
								if (value != null && value.equals("null")) {
									value = "";
								}
								String value_number = (String) v1.get(4);

								int M_Attribute_ID = Integer.parseInt(m_attribute_id_str);
								int mAttributeInstance_Id = 0;
								MAttributeInstance mAttributeInstance1 = new MAttributeInstance(ctx,
										mAttributeInstance_Id, trxname);
								mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
								mAttributeInstance1.setM_AttributeSetInstance_ID(MAttributeSetInstanceTo_ID);
								BigDecimal valueNumber = Env.ZERO;
								boolean isSetValueNumber = false;
								if (z == 0) {
									int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
									if (M_AttributeValue_ID > 0) {
										mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
									}
								}
								if (MAttribute.ATTRIBUTEVALUETYPE_List.equals(attributes[z].getAttributeValueType())) {
									int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
									if (M_AttributeValue_ID > 0) {
										mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
									}
								}
								try {
									valueNumber = new BigDecimal(value);
									isSetValueNumber = true;
								} catch (Exception e) {
									isSetValueNumber = false;
									System.out.println("e::" + e.getMessage());
								}

								if (isSetValueNumber) {
									mAttributeInstance1.setValueNumber(valueNumber);
								}
								mAttributeInstance1.setValue(value);
								if (!mAttributeInstance1.save()) {
									MAttributeSetInstanceTo_ID = 0;
								}
								// System.out.println("m_attribute_id:::"+m_attribute_id_str+"isActive:"+isActive+"m_attributevalue_id:"+m_attributevalue_id+"value:"+value+"value_number:"+value_number);
							}
						}

					}

				}
			}
		}

		/*
		 * =================================================================
		 * 
		 * int M_AttributeSet_ID=0; int MAttributeSetInstance_ID=0; ArrayList
		 * attribUse=new ArrayList(); MProduct bproduct=new
		 * MProduct(Env.getCtx(),M_Product_ID, get_TrxName());
		 * //System.out.println("bproduct*************productName"+bproduct.getName()+
		 * "attributesetInstanceFrom::::::::"+attributesetInstanceFrom); String
		 * firstVal=""; String anotherVal=""; MAttributeSet
		 * mAttributeSet1=bproduct.getAttributeSet(); if(attributesetInstanceFrom !=null
		 * && !attributesetInstanceFrom.equals("---")) { StringTokenizer st = new
		 * StringTokenizer(attributesetInstanceFrom,"_");
		 * 
		 * int count=0; while(st.hasMoreTokens()) {
		 * //System.out.println("bproduct*************productName"+bproduct.getName()+
		 * "attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
		 * System.out.println("st.countTokens()::"+st.countTokens());
		 * System.out.println("-----a----firstVal::count="+count+"--"+firstVal);
		 * if(count==0) { firstVal = st.nextToken(); count++;
		 * System.out.println("-----b----firstVal::count="+count+"--"+firstVal);
		 * continue; } else { anotherVal=st.nextToken(); count++;
		 * System.out.println("-----c----anotherVal::count="+count+"--"+anotherVal); }
		 * // System.out.println("-----d----firstVal::count="+count+"--"+firstVal); }
		 * 
		 * // System.out.println("-----e----firstVal::count="+count+"--"+firstVal);
		 * 
		 * //System.out.println("-----mAttributeSet1::"+mAttributeSet1+
		 * "--mAttributeSet1.isMandatoryAlways()::"+mAttributeSet1.isMandatoryAlways()+
		 * "mAttributeSet1.isInstanceAttribute()::"+mAttributeSet1.isInstanceAttribute()
		 * +"mAttributeSet1name::"+mAttributeSet1.getName());
		 * 
		 * if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() &&
		 * mAttributeSet1.isInstanceAttribute()) {
		 * M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID(); if(M_AttributeSet_ID
		 * !=0) { String sql = "SELECT mau.M_Attribute_ID,mau.SeqNo " +
		 * " FROM M_AttributeUse mau" +
		 * " WHERE mau.M_AttributeSet_ID="+M_AttributeSet_ID+"" + " ORDER BY mau.SeqNo";
		 * System.out.println("sql::"+sql); try { PreparedStatement pstmt =
		 * DB.prepareStatement(sql.toString(), get_TrxName()); ResultSet rs =
		 * pstmt.executeQuery(); while (rs.next()) { int M_Attribute_ID=rs.getInt(1);
		 * String seqNo=rs.getString(2); Vector v=new Vector();
		 * v.add(0,""+M_Attribute_ID); v.add(1, seqNo); attribUse.add(v);
		 * System.out.println(rs.getInt(1)+"-"+ rs.getString(2)); } rs.close();
		 * pstmt.close(); } catch (SQLException e) { log.log(Level.SEVERE,
		 * sql.toString(), e); }
		 * 
		 * String desc=firstVal; //
		 * System.out.println("attribUse.size()::"+attribUse.size());
		 * //System.out.println("attribUse::"+attribUse); String defaultVal="0"; for(int
		 * y=0;y< attribUse.size()-1;y++) { /** Rifat Added 23 Dec 2018 Update attribute
		 * hatch date by production movement date
		 * 
		 * //desc=desc+"_"+defaultVal;// blocked rifat
		 * if(mAttributeSet1.get_ID()==1000001){ if(y==5){
		 * 
		 * String hatch_date = productiondate.toString(); desc=desc+"_"+ hatch_date; }
		 * else{ desc=desc+"_"+defaultVal; } } else{ desc=desc+"_"+defaultVal; } //rifat
		 * end
		 * 
		 * 
		 * } //System.out.println("desc::"+desc);
		 * 
		 * //MAttributeSetInstance mAttributeSetInstance=new
		 * MAttributeSetInstance(ctx,MAttributeSetInstance_ID,null);
		 * MAttributeSetInstance mAttributeSetInstance=new
		 * MAttributeSetInstance(ctx,MAttributeSetInstance_ID, get_TrxName());
		 * mAttributeSetInstance.setDescription(desc);
		 * mAttributeSetInstance.setMAttributeSet(mAttributeSet1); /** Rifat Added 23
		 * Dec 2018 update Ad_org_id for MAttributeInstance record
		 * 
		 * 
		 * mAttributeSetInstance.setAD_Org_ID(AD_Org_ID); //Rifat End
		 * mAttributeSetInstance.save();
		 * MAttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID()
		 * ; // System.out.println("--------3----------MAttributeSetInstance_ID::"+
		 * MAttributeSetInstance_ID);
		 * 
		 * for(int y=0;y< attribUse.size();y++) { Vector v=(Vector)attribUse.get(y);
		 * String M_Attribute_ID_str=(String)v.get(0); int
		 * M_Attribute_ID=Integer.parseInt(M_Attribute_ID_str); String
		 * seqNo=(String)v.get(1); int mAttributeInstanc_Id=0; //MAttributeInstance
		 * mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id,null);
		 * MAttributeInstance mAttributeInstance1=new
		 * MAttributeInstance(ctx,mAttributeInstanc_Id, get_TrxName());
		 * mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
		 * mAttributeInstance1.setM_AttributeSetInstance_ID(MAttributeSetInstance_ID);
		 * String value="0"; BigDecimal valueNumber=Env.ZERO; boolean
		 * isSetValueNumber=false; if(seqNo !=null && seqNo.equals("10")) {
		 * value=firstVal; int
		 * M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
		 * if(M_AttributeValue_ID>0) {
		 * mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID); } } try {
		 * valueNumber=new BigDecimal(value); isSetValueNumber=true; } catch(Exception
		 * e) { isSetValueNumber=false; System.out.println("e::"+e.getMessage()); }
		 * 
		 * if(isSetValueNumber) { mAttributeInstance1.setValueNumber(valueNumber); }
		 * mAttributeInstance1.setValue(value); mAttributeInstance1.save(); }//for
		 * attribUse.size() end }//M_AttributeSet_ID!=0 if end }//mAttributeSet1 if end
		 * }//attributesetInstanceFrom if end
		 * 
		 */

		return MAttributeSetInstanceTo_ID;

	}// getAttributeSetInstaceToId end
	/*
	 * Get M_attributevalue_id
	 * 
	 * 
	 */

	public int getM_attributevalue_id(int M_Attribute_ID, String val) {
		int m_attributevalue_id = 0;
		String sql = "SELECT m_attributevalue_id " + " FROM  m_attributevalue " + " WHERE M_Attribute_ID="
				+ M_Attribute_ID + "" + " AND value ='" + val + "' " + "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				m_attributevalue_id = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return m_attributevalue_id;
	}

	// 15 jan query marged
	public Vector asiList(int M_AttributeSet_ID, int MAttributeSetInstanceID) {
		Vector v = null;
		Vector v1 = null;
		String desc = "";
		ArrayList vList = new ArrayList();
		String sql = "" + "SELECT "
				+ " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber "
				// ,mau.M_Attribute_ID,mau.SeqNo
				+ " 	FROM  " + " 	m_attributeinstance  mai " + " 	,M_AttributeUse mau " + " 	WHERE "
				+ "     m_attributesetinstance_id=" + MAttributeSetInstanceID + "" + " 	and "
				+ "    mau.M_AttributeSet_ID=" + M_AttributeSet_ID + " "
				+ " 	and mai.m_attribute_id=mau.m_attribute_id " + " 	ORDER BY mau.SeqNo";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			int index = 0;
			while (rs.next()) {
				String m_attribute_id_str = rs.getString(1);
				String isActive = rs.getString(2);
				String m_attributevalue_id = rs.getString(3);
				String value = rs.getString(4);
				String value_number = rs.getString(5);

				if (value == null) {
					value = "0";
				}
				if (value != null && value.equals("null")) {
					value = "0";
				}
				v1 = new Vector();
				v1.add(0, "" + m_attribute_id_str);
				v1.add(1, "" + isActive);
				v1.add(2, "" + m_attributevalue_id);
				v1.add(3, "" + value);
				v1.add(4, "" + value_number);

				int m_attribute_id = Integer.parseInt(m_attribute_id_str);
				vList.add(index, v1);
				index++;// == Ayesha 15/07/2020 for selecting attribute
				desc = desc + "_" + value;
			}

			if (desc.startsWith("_")) {
				desc = desc.substring(1);
			}

			v = new Vector();
			v.add(0, desc);
			v.add(1, vList);
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return v;
	}

	public BigDecimal getProductList2(int AD_Org_ID, int M_Locator_ID, int M_Product_ID, int AttributeSetInstance_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		BigDecimal qtyavailable = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";
		if (AttributeSetInstance_ID > 0) {
			extq = " and s.M_AttributeSetInstance_ID  =" + AttributeSetInstance_ID + " ";
		} else {
			MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
			if (product.getM_AttributeSet_ID() > 0) {
				extq = " and s.M_AttributeSetInstance_ID > 0 ";
			}
		}
		sql = new StringBuffer("");
		sql.append(

				"SELECT " + " coalesce(sum(s.qtyonhand),0) AS QtyAvailable " + " FROM " + " M_StorageOnhand s "
						+ " WHERE " + "  s.M_Locator_ID=" + M_Locator_ID + "   and s.M_Product_ID = " + M_Product_ID
						+ extq + " and s.qtyonhand <> 0 " + " group by s.M_Product_ID "
						+ " having sum(s.qtyonhand) > 0 "

		/*
		 * "SELECT"+ //-- Product " coalesce(sum(s.qtyonhand),0) AS QtyAvailable" + //5
		 * 19 Nov 09 //" FROM M_Storage s"+ " FROM M_StorageOnhand s"+
		 * " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+ " WHERE " +
		 * " s.AD_Org_ID="+AD_Org_ID
		 * +" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 * " and s.M_Product_ID = " +M_Product_ID+
		 * //+" and s.M_AttributeSetInstance_ID = "+M_AttributeSetInstance_ID+ extq+
		 * " group by s.M_Product_ID " + " having sum(coalesce(s.qtyonhand ,0)) > 0 " +
		 */

		);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qtyavailable = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// System.out.println("data::"+data);
		return qtyavailable;
	}

	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ mp.getAD_Client_ID() + " and ad_org_id=" + AD_Org_ID + " and m_product_id= " + mp.getM_Product_ID()
				+ " and M_CostElement_ID=" + M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	private int get_S_Resource_ID(int AD_Org_ID, int M_Product_ID) {// () {

		int resource_id = 0;

		String sql = "select s_resource_id from pp_product_planning where m_product_id= " + M_Product_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				resource_id = rs.getInt(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return resource_id;
	}

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int M_locator_ID, int org_ID, int batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";
		MProduct product = new MProduct(Env.getCtx(), m_pro_ID, null);
		if (product.getM_AttributeSet_ID() > 0) {
			extq = " and s.M_AttributeSetInstance_ID > 0 ";
		}

		sql = new StringBuffer("");
		
		/*
		sql.append("SELECT s.M_AttributeSetInstance_ID, " + " coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  "
				+ " FROM  M_StorageOnHand s"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " and s.M_locator_ID = " + M_locator_ID + " " + " and s.qtyonhand > 0 " + extq + ""
				+ " group by s.M_AttributeSetInstance_ID,asi.guaranteedate " + " order by asi.guaranteedate");
		*/
		
		sql.append("SELECT s.M_AttributeSetInstance_ID,  coalesce(sum(s.qtyonhand),0) AS QtyAvailable ,1 as isbatch\n" + 
				"FROM  	M_StorageOnHand s\n" + 
				"WHERE 	s.AD_Org_ID="+org_ID+" AND s.AD_Client_ID="+AD_Client_ID+" and s.M_locator_ID ="+M_locator_ID+" AND s.M_Product_ID ="+m_pro_ID+"	\n" + 
				"	and s.M_AttributeSetInstance_ID  in \n" + 
				"		(select coalesce (M_AttributeSetInstance_ID,0) from m_batchline  where m_batch_ID = "+batch_ID+" and M_Product_ID ="+m_pro_ID+")\n" + // and qtyonhand > 0 
				"	and s.qtyonhand > 0 \n" + extq+
				"group by s.M_AttributeSetInstance_ID\n" + 
				"Union all \n" + 
				"SELECT s.M_AttributeSetInstance_ID,  coalesce(sum(s.qtyonhand),0)  AS QtyAvailable   ,2 as isbatch\n" + 
				"FROM  	M_StorageOnHand s\n" + 
				"WHERE 	s.AD_Org_ID="+org_ID+" AND s.AD_Client_ID="+AD_Client_ID+" and s.M_locator_ID ="+M_locator_ID+" AND s.M_Product_ID ="+m_pro_ID+"	\n" + 
				"	and s.M_AttributeSetInstance_ID not in \n" + 
				"		(select coalesce (M_AttributeSetInstance_ID,0) from m_batchline where m_batch_ID = "+batch_ID+" and M_Product_ID ="+m_pro_ID+" )\n" +  //and qtyonhand > 0
				"	 and s.qtyonhand > 0 \n" + extq+
				"group by s.M_AttributeSetInstance_ID\n" + 
				"order by isbatch,M_AttributeSetInstance_ID");
		
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(2).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					line.add(rs.getInt(3)); //isbatch == 1
					data.add(line);
				}
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;

	}

	private int getInternalUseDocType() {
		int doctype_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id =" + AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				doctype_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return doctype_ID;
	}

	private int getChargeID() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " AND Isactive='Y'  ANd  Name='Production Expenses Other'" + "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_Charge_ID;

	}
	
	private int  getbranch(int bp_ID) {
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int Org_ID=0;

		sql.append( "select l.AD_Org_ID, l.branch from  " + 
				" t_cbfline l " + 
				" join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  " + 
				" where lbp.C_Bpartner_ID =   "+bp_ID
				);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Org_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
		return Org_ID;
	}

}
