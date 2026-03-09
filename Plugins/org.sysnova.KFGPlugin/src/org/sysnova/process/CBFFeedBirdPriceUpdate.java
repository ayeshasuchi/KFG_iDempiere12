package org.compiere.process;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.IProductPricing;
import org.compiere.model.MMovementLine;
import org.compiere.model.MProductPricing;
import org.compiere.model.X_M_BatchLine;
import org.compiere.model.X_T_Product_Issue;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;



public class CBFFeedBirdPriceUpdate  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
	
	protected void prepare ()
	{
		
	}



	@Override
	protected String doIt() throws Exception {
		
		ArrayList dataset = new ArrayList();
		dataset.clear();
		StringBuffer sql = new StringBuffer("");
		sql.append(" Select M_BatchLine_ID,m_product_id,m_movementline_id , movementdate,moveproducttype from M_BatchLine"
				//+ " Where moveproducttype in ('Bird')"
				+ " Where moveproducttype in ('Bird','Feed')"
				//+ " and  M_Batch_ID=1006292"
				+ " and coalesce(marketprice,0)=0 order by M_BatchLine_ID");
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				line.add(rs.getTimestamp(4));
				line.add(rs.getString(5));
				dataset.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		for (int j = 0; (j < dataset.size()) ; j++) {
			Vector datasetLine = (Vector) dataset.get(j);
			int M_BatchLine_ID=Integer.valueOf(datasetLine.get(0) + "").intValue();
			int m_product_id=Integer.valueOf(datasetLine.get(1) + "").intValue();
			int m_movementline_id=Integer.valueOf(datasetLine.get(2) + "").intValue();
			Timestamp movementdate = (Timestamp) datasetLine.get(3);
			String moveproducttype = (String) datasetLine.get(4);
			
			if(moveproducttype.compareTo("Feed")==0) {
				int M_PriceList_ID=1000015;//Feed Sales Price List
				BigDecimal price = Env.ZERO;
		        MProductPricing m_productPrice = null;
		        if (M_PriceList_ID != 0) {
		            m_productPrice = getProductPricing(M_PriceList_ID, m_product_id, 0, Env.ONE, movementdate, true);
		            price = m_productPrice.getPriceStd();
		            if(price.signum()==1) {
		            	X_M_BatchLine M_BatchLine = new X_M_BatchLine(Env.getCtx(), M_BatchLine_ID,get_TrxName());
			            M_BatchLine.setMarketPrice(price);
			            boolean isSave=M_BatchLine.save();		
			            if(!isSave){
			            	 this.rollback();
			            }
			            else {
			            	 this.commit();
			            }
		            }
		            
		        }
			}
			else if(moveproducttype.compareTo("Bird")==0) {
				MMovementLine movementLine = new MMovementLine(Env.getCtx(), m_movementline_id,get_TrxName());
				int AD_Org_ID=movementLine.getAD_Org_ID();
				String sql1 = "select m_pricelist_id from M_PriceList where"
						+ " ad_org_id =? and isactive ='Y'"
						+ " and pricelisttype ='Regular' and upper(name) like upper('%region sales price')";
					int M_PriceList_ID = DB.getSQLValue(get_TrxName(), sql1, AD_Org_ID);
					if(M_PriceList_ID>1) {
						BigDecimal price = Env.ZERO;
				        MProductPricing m_productPrice = null;
				        if (M_PriceList_ID != 0) {
				            m_productPrice = getProductPricing(M_PriceList_ID, m_product_id, 0, Env.ONE, movementdate, true);
				            price = m_productPrice.getPriceStd();
				            if(price.signum()==1) {
				            	X_M_BatchLine M_BatchLine = new X_M_BatchLine(Env.getCtx(), M_BatchLine_ID,get_TrxName());
					            M_BatchLine.setMarketPrice(price);
					            boolean isSave=M_BatchLine.save();		
					            if(!isSave){
					            	 this.rollback();
					            }
					            else {
					            	 this.commit();
					            }
				            }          
				        }
					}else {
						String sql2 = "select c.m_pricelist_id from C_Order c"
								+ " join c_orderline cl on (c.c_order_id=cl.c_order_id)"
								+ " Join m_pricelist mp on (c.m_pricelist_id=mp.m_pricelist_id)"
								+ " where c.ad_org_id =? and c.dateordered ='"+movementdate
								+ "' and issotrx ='Y' and c.c_activity_id =1000005 and cl.m_product_id=? "
								+ " and mp.pricelisttype ='Regular' and upper(mp.name) like upper('%region sales price')";			
							M_PriceList_ID = DB.getSQLValue(get_TrxName(), sql2, AD_Org_ID,m_product_id);
							if(M_PriceList_ID>1) {
								BigDecimal price = Env.ZERO;
						        MProductPricing m_productPrice = null;
						        if (M_PriceList_ID != 0) {
						            m_productPrice = getProductPricing(M_PriceList_ID, m_product_id, 0, Env.ONE, movementdate, true);
						            price = m_productPrice.getPriceStd();
						            if(price.signum()==1) {
						            	X_M_BatchLine M_BatchLine = new X_M_BatchLine(Env.getCtx(), M_BatchLine_ID,get_TrxName());
							            M_BatchLine.setMarketPrice(price);
							            boolean isSave=M_BatchLine.save();		
							            if(!isSave){
							            	 this.rollback();
							            }
							            else {
							            	 this.commit();
							            }
						            }            
						        }
							}
							else {
								sql2 = "Select M_PriceList_ID from M_PriceList "
							            + " where isActive='Y' and isSOPriceList='Y' "
							            + " and PriceListType like 'Regular'"
							            + " and C_Activity_ID = 1000005 and upper(name) like upper('%region sales price')"
							            + " and C_SalesRegion_ID in (Select distinct C_SalesRegion_ID from T_SalesOfficeAssign "
							            + " where salesOffice_ID=?)"; 
								
									M_PriceList_ID = DB.getSQLValue(get_TrxName(), sql2, AD_Org_ID);
									if(M_PriceList_ID>1) {
										BigDecimal price = Env.ZERO;
								        MProductPricing m_productPrice = null;
								        if (M_PriceList_ID != 0) {
								            m_productPrice = getProductPricing(M_PriceList_ID, m_product_id, 0, Env.ONE, movementdate, true);
								            price = m_productPrice.getPriceStd();
								            if(price.signum()==1) {
								            	X_M_BatchLine M_BatchLine = new X_M_BatchLine(Env.getCtx(), M_BatchLine_ID,get_TrxName());
									            M_BatchLine.setMarketPrice(price);
									            boolean isSave=M_BatchLine.save();		
									            if(!isSave){
									            	 this.rollback();
									            }
									            else {
									            	 this.commit();
									            }
								            }            
								        }
									}
							
							}
					}

					
				
			}

		}
		
		//return PROCESS_STATUS_FAIL;
		return PROCESS_STATUS_SUCCESS;
	}
	
	public MProductPricing getProductPricing(int M_PriceList_ID, int M_Product_ID, int C_BPartner_ID,
            BigDecimal qtyOrdered, Timestamp dateOrdered, boolean m_IsSOTrx) {
        // Product Pricing
        MProductPricing m_productPrice = null;
        m_productPrice = new MProductPricing(M_Product_ID, C_BPartner_ID, qtyOrdered, m_IsSOTrx);
        m_productPrice.setM_PriceList_ID(M_PriceList_ID);
        m_productPrice.setPriceDate(dateOrdered);
        m_productPrice.calculatePrice();
        return m_productPrice;
    } // getProductPrice
}	
		
	
