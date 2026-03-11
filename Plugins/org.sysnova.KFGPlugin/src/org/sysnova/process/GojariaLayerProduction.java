package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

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
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.sysnova.model.MProductionExt;


public class GojariaLayerProduction extends SvrProcess
{
	ArrayList data=new ArrayList();
	ArrayList runIDs=new ArrayList();
	Trx trx = null;
	Properties ctx = Env.getCtx();
	private String info="";
	private int M_Locator_ID=0;
	BigDecimal productQty = Env.ZERO;
	String runID = null;
	boolean isSave=false; 
	static String errorMsg = null;
	
	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
		
		
	}

	@Override
	protected String doIt() throws Exception {
		// TODO Auto-generated method stub
		int M_Product_ID = 0;
		
		getFinishProduct();
		try
		{
			
		    M_Locator_ID = getLocators();
			for (int i = 0; i < runIDs.size(); i++)
			{
				Vector productLine=(Vector)runIDs.get(i);
				M_Product_ID= ((Integer)productLine.get(0));
				
				Timestamp Date = (Timestamp)productLine.get(1);
				if(M_Product_ID > 0)
				{
					System.out.println(M_Product_ID);
					executeQuery(M_Product_ID,Date);
					generateProduction(M_Product_ID,Date);
					dispose();
				}
				
			}
		}
		catch(Exception ex)
		{
			System.out.println(ex.getMessage());
		}
		finally
		{
			if(runIDs.size()>0)
			{
				runIDs.clear();
			}
		}
		return info;
	}
	
	
	private void getFinishProduct()
	{
		Timestamp now = new Timestamp(System.currentTimeMillis());
		System.out.println(now);
		String sql=
		       " SELECT Distinct mp.M_Product_ID,mp.value,movementdate "
		      +" FROM "
		      +" T_Run r "
		      +" Join M_Product mp on (mp.M_Product_ID = r.M_Product_ID)"
		      +" WHERE r.processed = 'N' and r.ad_org_id= 1000049 and r.type = 'L'"
		      +" GROUP BY r.type,mp.M_Product_ID,mp.value,movementdate"
		      +" ORDER BY mp.M_Product_ID,movementdate "
		      +" ";
		System.out.println("getFinishProduct::sql"+sql);
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getTimestamp(3));
				runIDs.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}	//	getProducts
	
	
	private void executeQuery(int M_Product_ID,Timestamp Date)
	{
		
		BigDecimal productionQty =  Env.ZERO;
		Date= Util.removeTime(Date);
		
		String sql = null;
		
		if(M_Product_ID > 0)
		{
			sql = 
					 " SELECT mp.m_product_id,mp.value||'-'||mp.name as product,round(sum(i.movementqty),4) as movementqty," 
					+" max(producedqty.productionqty) as productionqty "
					+" ,max(producedqty.array_to_string ) as array_to_string "
					+" FROM "
					+" T_Run r "
					+" JOIN T_RunIngredient i on (r.t_run_id = i.t_run_id) "
					+" JOIN M_Product mp on (i.m_product_id = mp.m_product_id) "
					+" JOIN "
					+" (select round(sum(r.productionqty),4) as productionqty "
					+" ,array_to_string( array_agg(distinct r.t_run_id),',' ) as array_to_string "
					+" FROM "
					+" T_Run r "
					+" WHERE "
					+" r.processed='N' and r.ad_org_id = 1000049 and r.type = 'L' "
					+" AND r.M_Product_ID= "+M_Product_ID+" AND movementdate = '"+Date+"') as producedqty on(1=1) "
					+" WHERE "
					+" r.processed='N' "
					+" AND r.ad_org_id= 1000049 and r.type = 'L' " 
					+" AND r.M_Product_ID= "+M_Product_ID+" "
					+" AND r.movementdate = '"+Date+"' "
					+" group by r.type,mp.m_product_id,product "
					+" order by product"
				    +" ";
			
			
		}
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(true));
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2)); //product_id,name
				line.add(pp); 
				line.add(rs.getBigDecimal(3));									 //movementqty
				productionQty = rs.getBigDecimal(4);
				runID = rs.getString(5);
				data.add(line);
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		productQty = productionQty;
		System.out.println(runID);
		
	}
	
	private int getLocators()
	{
		int M_Locator_ID = 0;
		String sql = ""
			+" SELECT M_Locator_ID,Value  FROM  M_Locator  " 
			+" WHERE  ad_org_id=1000049"
			+" AND value like '%-RawMaterials%'"
			+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			{
				M_Locator_ID = rs.getInt(1);
			}
			
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_Locator_ID;
	}
	
	public void dispose()
	{
		if(data.size() > 0)
		{
			data.clear();
		}
		productQty = Env.ZERO;
		runID = null;
		
	}
	
	
	private String isAvailableProducts(int M_Product_ID,Timestamp Date) throws Exception
	{
		String shortage_msg="";
		String sql = null;
		
		MProduct product=new MProduct(Env.getCtx(),M_Product_ID,null);
		String productValue=product.getValue();
		String prodName=product.getName();
		
		sql = "	SELECT product "+
			  " from(SELECT r.ad_client_id, r.ad_org_id,mp.m_product_id, mp.value product, "+
			  " coalesce(round(sum(i.movementqty),4), 0) as movementqty, "+
			  " mp.name as pname "+
			  " FROM T_Run r "+
			  " JOIN T_RunIngredient i on (r.t_run_id = i.t_run_id) "+
			  " JOIN M_Product mp on (i.m_product_id = mp.m_product_id) "+
			  " WHERE r.processed='N' "+
			  " and r.T_Run_ID in ("+runID+") "+
			  " group by r.ad_client_id, r.ad_org_id, r.type, mp.m_product_id, mp.value) "+
			  " as plc where plc.movementqty > "+
			  " (select coalesce(round(sum(s.qtyonhand),4), 0) "+
			  //" from m_storage s "+    //Ayesha
			  " from M_StorageOnHand s "+
			  " where s.m_locator_id in(select m_locator_id from m_locator l "+
			  " where l.ad_org_id = plc.ad_org_id and l.value like '%RawMaterials') "+
			  " and s.m_product_id = plc.m_product_id and s.qtyonhand <> 0) " +
			  " or plc.movementqty > "+
			  " (select coalesce(round(sum(mc.currentqty),4), 0) as currentqty "+
			  " from m_cost mc "+
			  " where mc.ad_client_id = 1000000 and mc.ad_org_id = plc.ad_org_id and "+
			  " mc.m_product_id = plc.m_product_id and mc.m_costelement_id = 1000001) "+
			  " order by product"+
			  " ";
		try
		{
			System.out.println("AvailableProducts Qry: " +sql);
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			
			int k = 0;
			while (rs.next())
			{
				if(k==0)
					shortage_msg = "Shortage ProductList For "+prodName+" AND Date "+ Date +": ";
				shortage_msg = shortage_msg + rs.getString(1) + "," ;
				k =1;
				
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			  
		
		
		return shortage_msg;
	}
	
	
	
	/**************************************************************************
	 *	Generate Production
	 */
	private void generateProduction (int M_Product_ID,Timestamp Date)
    {	
		//Timestamp now = new Timestamp(System.currentTimeMillis());
		int M_Production_ID = 0;
		Boolean isCommit=true; //=====Added by shusmita on 2020-07-03
		
		BigDecimal m_qty = Env.ONE;
		try
		{
			/*============To Check Availability,2017-04-05============*/
			int rows = data.size();
			int productId = 0;
			
			String msg = isAvailableProducts(M_Product_ID,Date);
			System.out.println(msg);
			if(msg != null && !msg.equals(""))
			{
				info = info + msg;
				return;
			}
				
			
			/*========================*/
			
			String trxName  = Trx.createTrxName("RptePrdtnPro");
			trx = Trx.get(trxName, true);
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
		    trx.start();
			System.out.println("IsTransaction Active: "+trx.isActive());
			
			
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		    if(trx.isActive())
		    {
		    	MProductionExt mp = new MProductionExt(Env.getCtx(), 0 , trx.getTrxName());
		    	mp.setName("production-"+Date);
		    	mp.setMovementDate(Date);
		    	mp.set_ValueOfColumn("IsCreated", true);
		    	//mp.setIsCreated(true);
		    	mp.setAD_Org_ID(1000049); /*Gojaria FeedMill*/
		    	boolean isSaveProduction=mp.save();
				M_Production_ID=mp.getM_Production_ID();
				if(!isSaveProduction)
				{
					info=info + "Error :Not Saved Production";
					isCommit=false; //=====Added by shusmita on 2020-07-03
				}
				else
				{
					mp.setDescription(M_Production_ID+"[ Run("+runID+")"+"]");
					//mp.save(); //=====Blocked by shusmita on 2020-07-03
					//=====Added by shusmita on 2020-07-03
					if(!mp.save()) {
						info=info + "Error :Description Not Updated Production";
						isCommit=false; 
					}
					//====End
				
					String sql = "Update M_Production set AD_Client_ID= '"+AD_Client_ID+"' "
                            +" Where M_Production_ID='"+M_Production_ID+"' "
                            +"";	
					int no = DB.executeUpdate(sql,trx.getTrxName());
					
					if(no<=0) {
						info=info + "Error :Client Not Updated Production";
						isCommit=false;//=====Added by shusmita on 2020-07-03
					}

				}
		    	if(isCommit == true)  { //=====Added by shusmita on 2020-07-03
		    		
					info= info + M_Production_ID+"["+"production-"+Date+"]";
					
					//save MProductionPlan
					int M_ProductionPlan_ID=0;
					
					int productionPlanLine=0;  //Ayesha--19/06/2020
					MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), 0 , trx.getTrxName());
					mprodPlan.setM_Production_ID(M_Production_ID);
					mprodPlan.setM_Product_ID(M_Product_ID);
					mprodPlan.setM_Locator_ID(M_Locator_ID);
					mprodPlan.setAD_Org_ID(1000049);
					mprodPlan.setDescription(""); 
									
					//start Ayesha--19/06/2020
					productionPlanLine=productionPlanLine+10;
					mprodPlan.setLine(productionPlanLine);
					//end ayesha--19/06/2020
					
					m_qty = productQty.multiply(new BigDecimal(1000));
					mprodPlan.setProductionQty(m_qty);
					boolean isSaveProductionPlan=mprodPlan.save();
					
					//=====Added by shusmita on 2020-07-03
					if(!isSaveProductionPlan) {
						info=info + "Error :Production Plan Not Saved";
						isCommit=false;//=====Added by shusmita on 2020-07-03
					}
					//====End
					M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();				
					
					//save MProductionLine
					int lineCount = 0;
					int Line=0;
					//Inser product to be produced
					int M_ProductionLine_ID=0;
					MProductionLine mprodLine = null;
					if(isCommit==true) {
						mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName()); //13 Oct 10
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(M_Product_ID);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setAD_Org_ID(1000049);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
						mprodLine.setMovementQty(m_qty);
						mprodLine.setProcessed(false);
						Line=Line+100;
						mprodLine.setLine(Line);
						//mprodLine.save(); //=====Blocked by shusmita on 2020-07-03
						//=====Added by shusmita on 2020-07-03
						if(!mprodLine.save()) {
							info=info + "Error :Production Plan Line Not Saved";
							isCommit=false;//=====Added by shusmita on 2020-07-03
						}
						//====End
					}
	//				//	Get selected entries
					
					productId = 0;
					String name = null;
					for (int i = 0; i < rows && (isCommit==true); i++)
					{
						Vector productLine=(Vector)data.get(i);
						KeyNamePair pp=(KeyNamePair)productLine.get(1);
						productId=pp.getKey();
						name = pp.getName();
						BigDecimal qty = (BigDecimal)productLine.get(2);	
					   //	Create Line
						M_ProductionLine_ID=0;
						if(qty.compareTo(Env.ZERO)> 0 && (isCommit==true))//05 July 09
						{	
							mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName());
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(productId);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							mprodLine.setAD_Org_ID(1000049);
							mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
							mprodLine.setMovementQty(qty.negate());
							mprodLine.setProcessed(false);
							//mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							Line=Line+100;
							mprodLine.setLine(Line);
							
							if (mprodLine.save())
							{	
								lineCount++;
							}
							else
							{
								//=====Added by shusmita on 2020-07-03
								info=info + "Error :Production Line Not Saved";
								isCommit= false;
								//=====End
								
								log.log(Level.SEVERE, "Line not saved");
								System.out.println("Line not saved");
							}
						}
					}	//	line selected
		    	}
				//10 MAy code Added
				if(mp !=null && isCommit==true)
				{	
					System.out.println("GojariaLayerProduction run process 1 start");
					String retMsg="";
					RepeteProductionCOProcess productionProcess=new RepeteProductionCOProcess();
					retMsg=productionProcess.productionProcess(mp.getM_Production_ID(), trx);
					System.out.println("retMsg::"+retMsg); 
					if(retMsg !=null && !retMsg.equals("OK"))
					{
						isCommit=false;
						info=info + "Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
					    //
						System.out.println("GojariaLayerProduction order not saved");
						info= info + "Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.";
						isSave=false;
						//====Blocked by shusmita on 2020-07-03
						/*try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							errorMsg=e1.getMessage();
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}*/
					}
					else
					{
						mp.setDocStatus("CO");
						if(!mp.save()) {
							info="Error:"+retMsg +"\n Production is not updated with complete status.";
							isCommit = false;
						}
						if(isCommit==true) {
							//Update Run ID to Processed
							String sql = "Update T_Run set processed='Y' "
	                                    +" Where T_Run_ID in ("+runID+") "
	                                    +"";
							System.out.println("UpdateQry: " +sql);
							int no = DB.executeUpdate(sql,trx.getTrxName());
							sql = null;
							System.out.println(mp.isProcessed());
							if(no > 0)
							{
								//======Blocked by shusmita on 2020-07-03
								/*
								  trx.commit(true);
								  isSave=true;	
								 */
							}
							else
							{
								//======Added by shusmita on 2020-07-03
								isCommit=false;
								info= info + "Error :T_RUN can not be updated.";
								//=====End by shusmita
								
								//======Blocked by shusmita on 2020-07-03
								/*
								trx.rollback();
								isSave=false;
								*/
							}
						}
							
					}
					System.out.println("GojariaLayerProduction  run process 1 end\n\n\n\n\n\n======================================");
				} // End Process
				
				//=======Added by Shusmita on 2020-07-03
				if(isCommit == true)
				{
					trx.commit(true);
					isSave=true;		
				}
				else
				{
					trx.rollback();
					isSave=false;
				}
				//====End
		    }
		    else 
		    {
				System.out.println("Error :Transaction "+trx.getTrxName()+ " is unable to Active.Please try again.");
				info=info+"Transaction: "+trx.getTrxName()+" is unable to Active.Please try again.";	
				isSave = false;
			}
			
		}
		catch(Exception ex)
		{
			errorMsg=ex.getMessage();
			System.out.println("GojariaLayerProduction order exception "+ex.getMessage());
			info=info + "Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.";
			info = info + "GojariaLayerProduction order exception "+ex.getMessage();
			trx.rollback();
			isSave=false;
			
			
		}
		finally
		{
			if(trx != null)
			{
				  trx.close();
				  trx = null;
			}
		}
		//////////////////////////////
	    dispose();
		
   }

}
