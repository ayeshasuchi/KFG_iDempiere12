package org.libero.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MLocator;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.model.MRun;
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

public class RepeteProduction extends SvrProcess {
	ArrayList data = new ArrayList();
	ArrayList runIDs = new ArrayList();
	Trx trx = null;
	Properties ctx = Env.getCtx();
	private String info = "";
	private int M_Locator_ID = 0;
	BigDecimal productQty = Env.ZERO;
	String runID = null;
	boolean isSave = false;
	static String errorMsg = null;

	@Override
	protected void prepare() {
		// TODO Auto-generated method stub

	}

	// ==============for std cost
	int AD_Org_ID = 0;
	ArrayList issueData = new ArrayList();
	// end

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stub
		int M_Product_ID = 0;

		getFinishProduct();
		try {
			AD_Org_ID = 1000049;
			M_Locator_ID = getLocators();
			for (int i = 0; i < runIDs.size(); i++) {
				Vector productLine = (Vector) runIDs.get(i);
				M_Product_ID = ((Integer) productLine.get(0));

				Timestamp Date = (Timestamp) productLine.get(1);
				if (M_Product_ID > 0) {
					System.out.println(M_Product_ID);
					// ==============Ayesha for std cost
					executeQuery(M_Product_ID, Date);

					int S_Resource_ID = 0;

					if (S_Resource_ID == 0)
						S_Resource_ID = get_S_Resource_ID(AD_Org_ID, M_Product_ID);

					MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);

					MPPProductPlanning m_product_planning = null;
					m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID,
							product.getM_Product_ID(), get_TrxName());
					if (m_product_planning == null) {
						info = info + "MRP Error while Checking For <br>Product (" + product.getValue() + ") "
								+ product.getName() + ". Product Planning Not Found";
						// return info;
						continue;
					}
					if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
						info = info + " Product Planning BOM Formula Not Found For <br>Product (" + product.getValue()
								+ ") " + product.getName();
						// return info;
						continue;
					}
					if (m_product_planning.getAD_Workflow_ID() <= 0) {
						info = info + " Product Planning Workflow Not Found For <br>Product (" + product.getValue()
								+ ") " + product.getName();
						// return info;
						continue;
					}
					MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(), get_TrxName());
					if (!wf.isValid()) {
						info = info + " Product Workflow Not Valid For <br>Product (" + product.getValue() + ") "
								+ product.getName();
						// return info;
						continue;
					}
					if (m_product_planning.getPlanner_ID() <= 0) {
						info = info + " Product Planning Planner Not Found For <br>Product (" + product.getValue()
								+ ") " + product.getName();
						// return info;
						continue;
					}
					/*
					 * if(m_product_planning.getM_Warehouse_ID() <= 0) { isCommit=false; info =
					 * " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.
					 * getValue()+") "+product.getName(); return 0; }
					 */
					if (m_product_planning.getS_Resource_ID() <= 0) {
						info = info + " Product Planning getS_Resource_ID Not Found For <br>Product ("
								+ product.getValue() + ") " + product.getName();
						// return info;
						continue;
					}
					if (m_product_planning.getOrder_Policy() == null) {
						info = info + " Product Planning Order_Policy Not Fond For <br>Product (" + product.getValue()
								+ ") " + product.getName();
						// return info;
						continue;
					}
					if (!m_product_planning.getOrder_Policy()
							.equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
						info = info + " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("
								+ product.getValue() + ") " + product.getName();
						// return info;
						continue;
					}
					BigDecimal Order_Qty = productQty.multiply(new BigDecimal(1000));// m_qty;
					if (Order_Qty.compareTo(Env.ZERO) != 1) {
						info = info + " Product Planning OrderQty Should be Grater than Zero" + "For <br>Product ("
								+ product.getValue() + ") " + product.getName();

						// return info;
						continue;

					}
					int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

					MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
					MAcctSchema as = acctschemas[0];
					if (product.get_ID() > 1) {
						String costingMethod = product.getCostingMethod(as);
						if (costingMethod == null) {
							info = info + "No Costing Method For Product: " + product.getValue() + "-"
									+ product.getName();
							// return info;
							continue;
						}
						if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
							info = info + "COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue()
									+ "-" + product.getName();
							// return info ;
							continue;
						}
						int M_AttributeSet_ID = product.getM_AttributeSet_ID();
						if (M_AttributeSet_ID < 1) {
							info = info + "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
									+ product.getName() + " <br> Please contact with IT dept.";
							// return info ;
							continue;
						}
						if (product != null && product.get_ID() > 1 && product.isItem()) {
							BigDecimal cost = getCurrentcost(product, null);
							if (cost.signum() != 1) {
								MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName());
								info = info + "Product Standard Cost (Cost Element=Material) Not found. <br>Product: "
										+ product.getValue() + "-" + product.getName() + "<br> Organization: "
										+ org.getName();
								// return info ;
								continue;
							}
						} else {
							info = "Product Standard Cost Not found";
						}
						if (product.getM_AttributeSet_ID() <= 0) {
							info = info + "Product : " + product.getValue() + "- " + product.getName()
									+ " is not an Attribute Product";
							// return info;
							continue;
						}
					}
					// Rifat End
					// end
					issueData.clear();
					generateIssueEntry(M_Product_ID, Date);

					generateProduction(M_Product_ID, Date);
					dispose();
				}

			}
		} catch (Exception ex) {
			System.out.println(ex.getMessage());
		} finally {
			if (runIDs.size() > 0) {
				runIDs.clear();
			}
		}
		return info;
	}

	private void getFinishProduct() {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		System.out.println(now);
		String sql = " SELECT Distinct mp.M_Product_ID,mp.value,movementdate " + " FROM " + " T_Run r "
				+ " Join M_Product mp on (mp.M_Product_ID = r.M_Product_ID)"
				+ " WHERE r.processed = 'N' and r.ad_org_id= 1000049 and r.type = 'B'"
				+ " GROUP BY r.type,mp.M_Product_ID,mp.value,movementdate" + " ORDER BY mp.M_Product_ID,movementdate "
				+ " ";
		System.out.println("getFinishProduct::sql" + sql);
		int cnt = 1;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getTimestamp(3));
				runIDs.add(line);

				cnt++;

				if (cnt > 10)
					break;
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	} // getProducts

	private void executeQuery(int M_Product_ID, Timestamp Date) {

		BigDecimal productionQty = Env.ZERO;
		Date = Util.removeTime(Date);

		String sql = null;

		if (M_Product_ID > 0) {
			sql = " SELECT mp.m_product_id,mp.value||'-'||mp.name as product,round(sum(i.movementqty),4) as movementqty,"
					+ " max(producedqty.productionqty) as productionqty "
					+ " ,max(producedqty.array_to_string ) as array_to_string " + " FROM " + " T_Run r "
					+ " JOIN T_RunIngredient i on (r.t_run_id = i.t_run_id) "
					+ " JOIN M_Product mp on (i.m_product_id = mp.m_product_id) " + " JOIN "
					+ " (select round(sum(r.productionqty),4) as productionqty "
					+ " ,array_to_string( array_agg(distinct r.t_run_id),',' ) as array_to_string " + " FROM "
					+ " T_Run r " + " WHERE " + " r.processed='N' and r.ad_org_id = 1000049 and r.type = 'B' "
					+ " AND r.M_Product_ID= " + M_Product_ID + " AND movementdate = '" + Date
					+ "') as producedqty on(1=1) " + " WHERE " + " r.processed='N' "
					+ " AND r.ad_org_id= 1000049 and r.type = 'B' " + " AND r.M_Product_ID= " + M_Product_ID + " "
					+ " AND r.movementdate = '" + Date + "' " + " group by r.type,mp.m_product_id,product "
					+ " order by product" + " ";

		}
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(true));
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2)); // product_id,name
				line.add(pp);
				line.add(rs.getBigDecimal(3)); // movementqty
				productionQty = rs.getBigDecimal(4);
				runID = rs.getString(5);
				data.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		productQty = productionQty;
		System.out.println(runID);

	}

	private int getLocators() {
		int M_Locator_ID = 0;
		String sql = "" + " SELECT M_Locator_ID,Value  FROM  M_Locator  " + " WHERE  ad_org_id=1000049"
				+ " AND value like '%-RawMaterials%'" + " ORDER BY Value"; // 17 June 09

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				M_Locator_ID = rs.getInt(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_Locator_ID;
	}

	public void dispose() {
		if (data.size() > 0) {
			data.clear();
		}
		productQty = Env.ZERO;
		runID = null;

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
				+ " and s.m_product_id = plc.m_product_id and s.qtyonhand <> 0) " +
				/*
				 * " or plc.movementqty > "+
				 * " (select coalesce(round(sum(mc.currentqty),4), 0) as currentqty "+
				 * " from m_cost mc "+
				 * " where mc.ad_client_id = 1000000 and mc.ad_org_id = plc.ad_org_id and "+ //
				 * " mc.m_product_id = plc.m_product_id and mc.m_costelement_id = 1000001) "+
				 * " mc.m_product_id = plc.m_product_id and mc.m_costelement_id = 1000000) "+
				 */
				" order by product" + " ";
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
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return shortage_msg;
	}

	/**************************************************************************
	 * Generate Production
	 */
	private void generateProduction(int M_Product_ID, Timestamp Date) {
		if (issueData.size() <= 0)
			return;

		// Timestamp now = new Timestamp(System.currentTimeMillis());
		int M_Production_ID = 0;
		Boolean isCommit = true; // =====Added by shusmita on 2020-07-03

		BigDecimal m_qty = Env.ONE;
		try {
			/* ============To Check Availability,2017-04-05============ */
			int rows = data.size();
			int productId = 0;

			String msg = isAvailableProducts(M_Product_ID, Date);
			System.out.println(msg);
			if (msg != null && !msg.equals("")) {
				info = info + msg;
				return;
			}

			/* ======================== */

			MPPOrder order = null;

			String trxName = Trx.createTrxName("RptePrdtnPro");
			trx = Trx.get(trxName, true);
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());

			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			if (trx.isActive()) {

				// ===========================PP_Order
				BigDecimal Order_Qty = productQty.multiply(new BigDecimal(1000));

				MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, trx.getTrxName());

				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				int PP_Order_ID = crt.createPPOrder(trx.getTrxName(), M_Product_ID, AD_Org_ID, loc.getM_Warehouse_ID(),
						0, Order_Qty, Date, M_Locator_ID);
				if (PP_Order_ID > 0 && isCommit) {
					order = new MPPOrder(Env.getCtx(), PP_Order_ID, trx.getTrxName());
					info = "Manufacturing Order No : " + order.getDocumentNo();

					// isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData);

					isCommit = crt.saveIssue(trx.getTrxName(), order, M_Product_ID, M_Locator_ID,
							loc.getM_Warehouse_ID(), Order_Qty, Date, issueData); // get all data from issueData1

					if (isCommit) {
						isCommit = crt.createReceipt(trx.getTrxName(), order, M_Locator_ID, M_Product_ID, 0, Order_Qty,
								Date);
						if (isCommit == false) {
							info = " Manufacturing Order not closed. ";
						} else {
							if (isCommit == true) {
								// Update Run ID to Processed
								String sql = "Update T_Run set processed='Y' " + " Where T_Run_ID in (" + runID + ") "
										+ "";
								System.out.println("UpdateQry: " + sql);
								int no = DB.executeUpdate(sql, trx.getTrxName());
								sql = null;
								// System.out.println(mp.isProcessed());
								if (no > 0) {
									// ======Blocked by shusmita on 2020-07-03
									/*
									 * trx.commit(true); isSave=true;
									 */
									order.setDescription(order.getDescription() + "[ Run(" + runID + ")" + "]");
									if (!order.save()) {
										isCommit = false;
										info = info + "Error : MFG Desc can not be updated.";
									}
								} else {
									// ======Added by shusmita on 2020-07-03
									isCommit = false;
									info = info + "Error :T_RUN can not be updated.";
									// =====End by shusmita

									// ======Blocked by shusmita on 2020-07-03
									/*
									 * trx.rollback(); isSave=false;
									 */
								}
							}
						}

					} else {
						info = " Products not issued .";
					}

				} else {
					info = "Manufacturing Order Not Saved.";
					isCommit = false;
				}

				/*
				 * 
				 * MProduction mp = new MProduction(Env.getCtx(), 0 , trx.getTrxName());
				 * mp.setName("production-"+Date); mp.setMovementDate(Date);
				 * mp.setIsCreated(true); mp.setAD_Org_ID(1000049); /*Gojaria FeedMill boolean
				 * isSaveProduction=mp.save(); M_Production_ID=mp.getM_Production_ID();
				 * if(!isSaveProduction) { info=info + "Error :Not Saved Production";
				 * isCommit=false; //=====Added by shusmita on 2020-07-03 } else {
				 * mp.setDescription(M_Production_ID+"[ Run("+runID+")"+"]"); //mp.save();
				 * //=====Blocked by shusmita on 2020-07-03 //=====Added by shusmita on
				 * 2020-07-03 if(!mp.save()) { info=info +
				 * "Error :Description Not Updated Production"; isCommit=false; } //====End
				 * 
				 * String sql = "Update M_Production set AD_Client_ID= '"+AD_Client_ID+"' "
				 * +" Where M_Production_ID='"+M_Production_ID+"' " +""; int no =
				 * DB.executeUpdate(sql,trx.getTrxName());
				 * 
				 * if(no<=0) { info=info + "Error :Client Not Updated Production";
				 * isCommit=false;//=====Added by shusmita on 2020-07-03 }
				 * 
				 * } if(isCommit == true) { //=====Added by shusmita on 2020-07-03
				 * 
				 * info= info + M_Production_ID+"["+"production-"+Date+"]";
				 * 
				 * //save MProductionPlan int M_ProductionPlan_ID=0;
				 * 
				 * int productionPlanLine=0; //Ayesha--19/06/2020 MProductionPlan mprodPlan =
				 * new MProductionPlan(Env.getCtx(), 0 , trx.getTrxName());
				 * mprodPlan.setM_Production_ID(M_Production_ID);
				 * mprodPlan.setM_Product_ID(M_Product_ID);
				 * mprodPlan.setM_Locator_ID(M_Locator_ID); mprodPlan.setAD_Org_ID(1000049);
				 * mprodPlan.setDescription("");
				 * 
				 * //start Ayesha--19/06/2020 productionPlanLine=productionPlanLine+10;
				 * mprodPlan.setLine(productionPlanLine); //end ayesha--19/06/2020
				 * 
				 * m_qty = productQty.multiply(new BigDecimal(1000));
				 * mprodPlan.setProductionQty(m_qty); boolean
				 * isSaveProductionPlan=mprodPlan.save();
				 * 
				 * //=====Added by shusmita on 2020-07-03 if(!isSaveProductionPlan) { info=info
				 * + "Error :Production Plan Not Saved"; isCommit=false;//=====Added by shusmita
				 * on 2020-07-03 } //====End
				 * M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
				 * 
				 * //save MProductionLine int lineCount = 0; int Line=0; //Inser product to be
				 * produced int M_ProductionLine_ID=0; MProductionLine mprodLine = null;
				 * if(isCommit==true) { mprodLine = new MProductionLine
				 * (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName()); //13 Oct 10
				 * mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
				 * mprodLine.setM_Product_ID(M_Product_ID);
				 * mprodLine.setM_Locator_ID(M_Locator_ID); mprodLine.setAD_Org_ID(1000049);
				 * mprodLine.setDescription("M_Production_ID="+M_Production_ID);
				 * mprodLine.setMovementQty(m_qty); mprodLine.setProcessed(false);
				 * Line=Line+100; mprodLine.setLine(Line); //mprodLine.save(); //=====Blocked by
				 * shusmita on 2020-07-03 //=====Added by shusmita on 2020-07-03
				 * if(!mprodLine.save()) { info=info + "Error :Production Plan Line Not Saved";
				 * isCommit=false;//=====Added by shusmita on 2020-07-03 } //====End } // // Get
				 * selected entries
				 * 
				 * productId = 0; String name = null; for (int i = 0; i < rows &&
				 * (isCommit==true); i++) { Vector productLine=(Vector)data.get(i); KeyNamePair
				 * pp=(KeyNamePair)productLine.get(1); productId=pp.getKey(); name =
				 * pp.getName(); BigDecimal qty = (BigDecimal)productLine.get(2); // Create Line
				 * M_ProductionLine_ID=0; if(qty.compareTo(Env.ZERO)> 0 && (isCommit==true))//05
				 * July 09 { mprodLine = new MProductionLine
				 * (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName());
				 * mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
				 * mprodLine.setM_Product_ID(productId);
				 * mprodLine.setM_Locator_ID(M_Locator_ID); mprodLine.setAD_Org_ID(1000049);
				 * mprodLine.setDescription("M_Production_ID="+M_Production_ID);
				 * mprodLine.setMovementQty(qty.negate()); mprodLine.setProcessed(false);
				 * //mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
				 * Line=Line+100; mprodLine.setLine(Line);
				 * 
				 * if (mprodLine.save()) { lineCount++; } else { //=====Added by shusmita on
				 * 2020-07-03 info=info + "Error :Production Line Not Saved"; isCommit= false;
				 * //=====End
				 * 
				 * log.log(Level.SEVERE, "Line not saved");
				 * System.out.println("Line not saved"); } } } // line selected } //10 MAy code
				 * Added if(mp !=null && isCommit==true) {
				 * System.out.println("Repete Production run process 1 start"); String
				 * retMsg=""; RepeteProductionCOProcess productionProcess=new
				 * RepeteProductionCOProcess();
				 * retMsg=productionProcess.productionProcess(mp.getM_Production_ID(), trx);
				 * System.out.println("retMsg::"+retMsg); if(retMsg !=null &&
				 * !retMsg.equals("OK")) { isCommit=false; info=info + "Error:"+retMsg
				 * +"\n Please check inventory. \nProduction order is not complete.Try after solving the error."
				 * ; // System.out.println("Repete production order not saved"); info= info +
				 * "Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.";
				 * isSave=false; //====Blocked by shusmita on 2020-07-03 /*try { trx.rollback();
				 * } catch(Exception e1) { errorMsg=e1.getMessage();
				 * System.out.println("trx Rollback Excep"+e1.getMessage()); } //block end }
				 * else { mp.setDocStatus("CO"); if(!mp.save()) { info="Error:"+retMsg
				 * +"\n Production is not updated with complete status."; isCommit = false; }
				 * if(isCommit==true) { //Update Run ID to Processed String sql =
				 * "Update T_Run set processed='Y' " +" Where T_Run_ID in ("+runID+") " +"";
				 * System.out.println("UpdateQry: " +sql); int no =
				 * DB.executeUpdate(sql,trx.getTrxName()); sql = null;
				 * System.out.println(mp.isProcessed()); if(no > 0) { //======Blocked by
				 * shusmita on 2020-07-03 /* trx.commit(true); isSave=true; //block end } else {
				 * //======Added by shusmita on 2020-07-03 isCommit=false; info= info +
				 * "Error :T_RUN can not be updated."; //=====End by shusmita
				 * 
				 * //======Blocked by shusmita on 2020-07-03 /* trx.rollback(); isSave=false;
				 * //block end } }
				 * 
				 * } System.out.
				 * println("Repete Production  run process 1 end\n\n\n\n\n\n======================================"
				 * ); } // End Process
				 * 
				 */

				// =======Added by Shusmita on 2020-07-03
				if (isCommit == true) {
					trx.commit(true);
					isSave = true;
				} else {
					trx.rollback();
					isSave = false;
				}
				// ====End
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "Transaction: " + trx.getTrxName() + " is unable to Active.Please try again.";
				isSave = false;
			}

		} catch (Exception ex) {
			errorMsg = ex.getMessage();
			System.out.println("Repete production order exception " + ex.getMessage());
			info = info + "Error :Production id:" + M_Production_ID + " Not Saved.Plese Give entry Again.";
			info = info + "Repete production order exception " + ex.getMessage();
			trx.rollback();
			isSave = false;

		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
		//////////////////////////////
		dispose();

	}

	// ==============ayesha for std cost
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
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return resource_id;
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
				+ mp.getAD_Client_ID() + " and ad_org_id=  1000049 " // + AD_Org_ID
				+ " and m_product_id= " + mp.getM_Product_ID() + " and M_CostElement_ID=" + M_CostElement_ID;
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
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	private void generateIssueEntry(int M_Product_ID, Timestamp Date) {
		String msg = "";
		try {
			msg = isAvailableProducts(M_Product_ID, Date);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.out.println(msg);
		if (msg != null && !msg.equals("")) {
			info = info + msg;
			return;
		}
		issueData.clear();
		int rows = data.size();
		int productId = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
		MAcctSchema as = acctschemas[0];

		for (int i = 0; i < rows; i++) {
			Vector productLine = (Vector) data.get(i);
			KeyNamePair pp = (KeyNamePair) productLine.get(1);
			productId = pp.getKey();
			BigDecimal qty = (BigDecimal) productLine.get(2);

			MProduct extra_product = new MProduct(Env.getCtx(), productId, null);

			if (extra_product.get_ID() > 1) {
				String costingMethod = extra_product.getCostingMethod(as);
				if (costingMethod == null) {
					info = info + "No Costing Method For Product: " + extra_product.getValue() + "-"
							+ extra_product.getName();
					// throw new AdempiereException("No Costing Method For Product:
					// "+extra_product.getValue()+"-"+extra_product.getName());
					return;
				}
				if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					info = info + "COSTINGMETHOD_StandardCosting Mandatory For Product: " + extra_product.getValue()
							+ "-" + extra_product.getName();

					// throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For
					// Product: "+extra_product.getValue()+"-"+extra_product.getName());
					return;
				}
				int M_AttributeSet_ID = extra_product.getM_AttributeSet_ID();
				if (M_AttributeSet_ID < 1) {
					info = info + "M_AttributeSet_ID setup Not Found For Product: " + extra_product.getValue() + "-"
							+ extra_product.getName() + " <br> Please contact with IT dept.";

					// throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product:
					// "+extra_product.getValue()+"-"+extra_product.getName()+" <br> Please contact
					// with IT dept.");
					return;
				}
				if (extra_product != null && extra_product.get_ID() > 1 && extra_product.isItem()) {
					BigDecimal cost = getCurrentcost(extra_product, null);
					if (cost.signum() != 1) {
						info = info + "Product Standard Cost (Cost Element=Material) Not found. Product: "
								+ extra_product.getValue() + "-" + extra_product.getName();

						// throw new AdempiereException("Product Standard Cost (Cost Element=Material)
						// Not found. Product: " + extra_product.getValue() +
						// "-"+extra_product.getName());
						return;
					}
				}
			}
			// Rifat End
			// =============ayesha for std cost
			Vector<Object> pline = new Vector<Object>();
			pline.add(productId);
			pline.add(qty);
			issueData.add(pline);
			// end
		}
	}

	// end

}
