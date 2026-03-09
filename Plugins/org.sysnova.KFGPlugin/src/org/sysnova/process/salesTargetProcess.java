package org.compiere.process;

import org.compiere.model.X_T_SalesForecast;
import org.compiere.process.SvrProcess;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;




	public class salesTargetProcess  extends SvrProcess{
		
		private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";
		//private final String URL = "jdbc:postgresql://172.16.253.240:5432/sms";

		java.sql.Connection con = null;

		
		protected void prepare ()
		{
		

		}	

		/**
		 * 	Process
		 *	@return info
		 * @throws SQLException 
		 *	@throws Exception
		 */
		ArrayList data=new ArrayList();
		String info="";
		protected String doIt () throws SQLException {
			
			ResultSet rss=null;
			PreparedStatement pstmt=null;
			java.sql.Connection conn = null;
			java.sql.Statement statement = null;
			java.sql.Connection myRemote = null;
			data.clear();
			
			int max_inboxID=getMaxInbox_ID();
			String mobNOnumber="";
			try
			{
				try{
					myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere"); 
				}
				catch(Exception e){
					return "Could not Connect to SMS Server.Please contact System Admin";
				}
				String query="";
		      
				query = " SELECT " +
						" text,number,smsdate,ID " +
						" FROM PUBLIC.INBOX " +
						" where id > " +  max_inboxID+ //id >= 84034 "+ //
						" and text like '@%' " +
                        " order by number,smsdate";
		        System.out.println("query::"+query);
                if(myRemote != null)
					statement = myRemote.createStatement(); 
                
		        rss=statement.executeQuery(query);
		        
				info = " <div style='width:980px; height:300px; overflow:auto;'><table border='0' width='100%'>";
 	
		        while(rss.next())
				{
			       try{
			        	String desig="";
						String descrip = rss.getString(1);
						String number  = rss.getString(2);
						mobNOnumber  = rss.getString(2).trim();
						Timestamp orderdate =rss.getTimestamp(3);
						Integer ID =rss.getInt(4);
						int sales_rep=0;
						StringBuffer sql2 = new StringBuffer("");
		        		sql2 = new StringBuffer("");
		        		sql2.append(
		        				" Select bp.C_BPartner_ID,job.name as desig1 " +
		        				" ,case when job.name like '%Regional Sales Manager%' then 'RSM'" +
		        				"       when job.name like 'Sales Manager'  then 'SM' "+
		        				" else '' end as desig "+
		        				" ,case when bp.isActive='Y' then 1 else 2 end act "+
		        				" from c_bpartner_Location  bpl "+
		        				" left join C_BPartner bp on (bp.C_BPartner_ID=bpl.C_BPartner_ID) "+
		        				" left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID) "+
		        				" left join HR_JOB job on (job.HR_JOB_ID=emp.HR_JOB_ID) "+
		        				" where phone like '%"+number +
		        				"%' order by act");
		        		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql2.toString());
		        		log.fine("InvSQL=" + sql2.toString());
	        			try
	        			{
	        				PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), null);
	        				ResultSet rs2 = pstmt2.executeQuery();
	        				if (rs2.next())
	        				{
	        					sales_rep=rs2.getInt(1);
	        					desig=rs2.getString(3);
	        				}
	        				rs2.close();
	        				pstmt2.close();
	        			}
		        		catch (SQLException e)
		        		{
		        			log.log(Level.SEVERE, sql2.toString(), e);
		        			continue;
		        		}
						if(sales_rep<1){
							info=info+" <tr><td> No Sales Rep ID Found For mobNO : "+mobNOnumber+"</td></tr>";
							continue;
						}
						
						descrip = descrip.replaceAll(" ","") ;
						BigDecimal rate=Env.ZERO;
						BigDecimal qty=Env.ZERO;
						
						//===========Added by Shusmita on 27-10-2016 for broiler price sms
						String[] broilerPrice_str=null;
						BigDecimal broilerPrice=Env.ZERO;
						if(descrip.contains(",$")){
							broilerPrice_str=descrip.split(",\\$");
							descrip=broilerPrice_str[0];
							String bprc=broilerPrice_str[1];
							String bprc_no="";
							bprc_no=broilerPrice_str[1].replaceAll("[^0-9?!\\.]","");

							try{
								if(bprc.contains(".")){
									String split_bprc[]=bprc.split("\\.");
									if(split_bprc.length > 1){
									String bprc_1=split_bprc[1];;
									if(bprc_1.equals(""))
										bprc_no=broilerPrice_str[1].replaceAll("[^0-9?!]","");	
									}
									else{
										bprc_no=broilerPrice_str[1].replaceAll("[^0-9?!]","");	
									}
								}
								broilerPrice=new BigDecimal(bprc_no);
							}
							catch(Exception e){
								broilerPrice=Env.ZERO;
							}
							System.out.println(broilerPrice_str[1]);
						}
						else if(descrip.contains("$")){
							broilerPrice_str=descrip.split("\\$");
							descrip=broilerPrice_str[0];
							try{
								broilerPrice=new BigDecimal(broilerPrice_str[1]);
							}
							catch(Exception e){
								broilerPrice=Env.ZERO;
							}
							System.out.println(broilerPrice_str[1]);
						}
						//===========Added by Shusmita on 27-10-2016 for broiler price sms

				        if(broilerPrice_str != null && broilerPrice_str.length > 0){
			        		//String[] prodData = descrip.split("\\$");
			        		//BigDecimal rate = new BigDecimal(prodData[1]);

			        		Vector<Object> line = new Vector<Object>();
			        		
							line.add(ID);
							line.add(orderdate);
							line.add(sales_rep);
							line.add(0); 
							line.add(0); 
							line.add(1000082); //===Product value="310030" name="C COBB 500 030" hard coded to keep broiler price
							line.add(broilerPrice); 
							line.add(Env.ZERO);
							line.add(desig);
							line.add(number);
							data.add(line);

						}
				        
				        //===End
						//==========End 
						
				        String[] tokensVal = descrip.split(",");
				        			        	
			        	String sQty="";
		                int C_BPartner_ID=0;
		                int M_Product_ID=0;
		                int C_SalesRegion_ID=0;
		                String sRate="";
		                String preval="";
				        
				        for(int i=0;i<tokensVal.length;i++){
				        	String val=tokensVal[i];
			                
				        	if(desig.equals(""))
				        	{				        						        		
				                if(i>0){
				                	preval=tokensVal[i-1];
				                	
				                	if(val.equalsIgnoreCase("p"))
				                		continue;
				                }			                	
			                	if(i == 0 || preval.equalsIgnoreCase("p") )
			                	{
					        		rate=Env.ZERO;
					        		String prodCode="";
					        		if(val.contains("@")){
						        		String[] prodData = val.split("@");
						        		prodCode=prodData[1];
					        		}
					        		else{
					        			if(preval.equalsIgnoreCase("p"))
							        		prodCode=val;
					        		}

					        		M_Product_ID=getProduct_ID(prodCode);
					        		if(M_Product_ID<1){
				        				info=info+"<tr><td>Product Code Not Found.PCODE: "+prodCode + " ---mobNO: "+mobNOnumber+"</tr></td>";
				        				continue;
				        			}					        		
					        		sRate=tokensVal[i+1];
					        		rate = new BigDecimal(sRate);
					        		 String bPCode=tokensVal[i+2];
						                C_BPartner_ID=getBPartner_ID(bPCode);
						            	if(C_BPartner_ID<1){
					        				info=info+"<tr><td>BP code Not Found.BPCODE: "+bPCode + " ---mobNO: "+mobNOnumber+"</tr></td>";
					        				continue;
					        			}				            	
							    		sQty=tokensVal[i+3];
						        		qty = new BigDecimal(sQty);	

							    		i=i+3;
					        	}
					        	else
					        	{					        		
						        	qty = Env.ZERO;
					                String bPCode=tokensVal[i];
					                C_BPartner_ID=getBPartner_ID(bPCode);
					            	if(C_BPartner_ID<1){
				        				info=info+"<tr><td> BP code Not Found.BPCODE: "+bPCode + " ---mobNO: "+mobNOnumber+" </tr></td>";
				        				continue;
				        			}				            	
						    		sQty=tokensVal[i+1];
					        		qty = new BigDecimal(sQty);	

						    		i=i+1;
					        	 }							        					        				        						       				        		
				        	}
				        	
			        		else if(desig.contains("RSM")){

			                	if(i == 0 ){
					        		rate=Env.ZERO;
					        		qty = Env.ZERO;
					        		String[] prodData = val.split("@");
					        		String prodCode=prodData[1];
					        		M_Product_ID=getProduct_ID(prodCode);
					        		if(M_Product_ID<1){
				        				info=info+"<tr><td> Product Code Not Found.PCODE: "+prodCode + " ---mobNO: "+mobNOnumber+" </tr></td>";
				        				continue;
				        			}					        		
					        		sRate=tokensVal[i+1];
					        		rate = new BigDecimal(sRate);
						    		sQty=tokensVal[i+2];
					        		qty = new BigDecimal(sQty);	

					        		i=i+2;
					        	}
					        	else{					        
						        		rate=Env.ZERO;
						        		qty = Env.ZERO;
						        		String prodCode=tokensVal[i];
						        		M_Product_ID=getProduct_ID(prodCode);
						        		if(M_Product_ID<1){
					        				info=info+"<tr><td> Product Code Not Found.PCODE: "+prodCode + " ---mobNO: "+mobNOnumber+" </tr></td>";
					        				continue;
					        			}					        		
						        		sRate=tokensVal[i+1];
						        		rate = new BigDecimal(sRate);
							    		sQty=tokensVal[i+2];
						        		qty = new BigDecimal(sQty);	

						        		i=i+2;
						        	 }	
			                }
			                else if(desig.contains("SM")){

			                	
			                	if(i>0){
			                		
				                	preval=tokensVal[i-1];
				                	
				                	if(val.equalsIgnoreCase("R"))
				                		continue;
				                }
			                	
			                	if(i == 0 || preval.equalsIgnoreCase("R") ){
			                	
			                		String rcode="";
				                	rate=Env.ZERO;
					        		qty = Env.ZERO;
					        		
					        		if(val.contains("@")){
					        			String[] prodData = val.split("@");
					        			rcode=prodData[1];
					        		}
					        		else{
					        			if(preval.equalsIgnoreCase("r"))
							        		rcode=val;
					        		}
					        		
					        		C_SalesRegion_ID=getRegion_ID(rcode);
					        		if(C_SalesRegion_ID<1){
				        				info=info+"<tr><td> Region Not Found. Region Name start with : "+rcode + " ---mobNO: "+mobNOnumber+" </tr></td>";
				        				continue;
				        			}	
					        		
					                String prodCode=tokensVal[i+1];
					        		M_Product_ID=getProduct_ID(prodCode);
					        		if(M_Product_ID<1){
				        				info=info+"<tr><td> Product Code Not Found.PCODE: "+prodCode + " ---mobNO: "+mobNOnumber+" </tr></td>";
				        				continue;
				        			}					        		
					        		sRate=tokensVal[i+2];
					        		rate = new BigDecimal(sRate);
						    		sQty=tokensVal[i+3];
					        		qty = new BigDecimal(sQty);	

					        		i=i+3;
					        	}
					        	else{					        
						        		qty = Env.ZERO;
						                String prodCode=tokensVal[i];
						        		M_Product_ID=getProduct_ID(prodCode);
						        		if(M_Product_ID<1){
					        				info=info+"<tr><td> Product Code Not Found.PCODE: "+prodCode + " ---mobNO: "+mobNOnumber+" </tr></td>";
					        				continue;
					        			}		
						        		sRate=tokensVal[i+1];
						        		rate = new BigDecimal(sRate);
						        		
							    		sQty=tokensVal[i+2];
						        		qty = new BigDecimal(sQty);	

							    		i=i+2;
						        	 }				               
			                	}
				        		
				        		Vector<Object> line = new Vector<Object>();
				        		
								line.add(ID);
								line.add(orderdate);
								line.add(sales_rep);
								line.add(C_SalesRegion_ID); 
								line.add(C_BPartner_ID); 
								line.add(M_Product_ID); 
								line.add(rate); 
								line.add(qty);
								line.add(desig);
								line.add(number);
								data.add(line);
				        }
				        
						
					}
			        catch (Exception eu) {
			        	info=info+" <tr><td> This data format is wrong.Mobile NO "+mobNOnumber+" </tr></td>";
						// TODO: handle exception
					}
				}
				rss.close();
				statement.close();	
				
				int countInbox=0;
				int countSalesForecast=0;
				int oldInboxID=0;
				
				if(data.size()>0){
					
					for (int i = 0; i < data.size(); i++){
						
						Vector line=(Vector)data.get(i);
																														
						int rowID=(Integer) line.get(0);
						Timestamp date= (Timestamp)line.get(1);
						int sales_repID=(Integer) line.get(2);
						int region_ID=(Integer) line.get(3);
						int bp_ID=(Integer) line.get(4);
						int prod_ID=(Integer) line.get(5);
						BigDecimal rate=(BigDecimal) line.get(6); 
						BigDecimal Qty=(BigDecimal) line.get(7); 
						String desig=(String) line.get(8); 
						String phone=(String) line.get(9); 

						X_T_SalesForecast salesForecast = new X_T_SalesForecast(Env.getCtx(),0,get_TrxName());
						salesForecast.setPrice(rate);
						salesForecast.setSalesRep_ID(sales_repID);
						salesForecast.setDateOrdered(date);
						salesForecast.setinbox_id(rowID);
						salesForecast.setC_BPartner_ID(bp_ID);
						salesForecast.setC_SalesRegion_ID(region_ID);
						salesForecast.setM_Product_ID(prod_ID);
						salesForecast.setQty(Qty);
						salesForecast.setPhone(phone);
                        Boolean issave= salesForecast.save();
                        
                        if(! issave){
                        	return "@Error@";
                        }
                        else{
                        	countSalesForecast=countSalesForecast+1;

                        	if(i==0){
    							countInbox=countInbox+1;
    						}  
                        	else{
                        		if(oldInboxID != rowID){
                        			countInbox=countInbox+1;
                        		}
                        	}
                        	
    						oldInboxID=rowID;
                        }
					}
				}
				else{
					info=info+ " No Data Found";
				}
				
				info=info+"</table></div>";
				
				addLog (0, null, new BigDecimal (countSalesForecast),"@T_SalesForecast@: @Inserted@");
				addLog (0, null, new BigDecimal (countInbox), "@Inbox Table Data @: @Processed@");
				addLog (0, null, new BigDecimal (0), info);
		    }
	        
			catch (Exception e)
			{
				 info=info+" Could not connect to SMS Server to process Data.";
			}
			finally
			{
				try 
				{
					if(rss !=null)
						rss.close();
					if(pstmt !=null)
						pstmt.close();
					if(conn !=null)
						conn=null;
					if(myRemote!=null)
						myRemote.close();
					myRemote = null;
					
				} 		
				catch (Exception e) 
				{
					 System.out.println("SQL Exception::"+e.getMessage());
					// TODO Auto-generated catch block
					e.printStackTrace();
				}				
            }

		return "Ok Created";
		}
	
	private int getBPartner_ID(String bPCode){
		
		int C_BPartner_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(
				"select C_BPartner_ID from c_bpartner where upper(value) ='"+bPCode.toUpperCase() +
				"'");
		System.out.println("decisiondate sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_BPartner_ID=rs1.getInt(1);
				System.out.println();
			}
		rs1.close();
		pstmt1.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_BPartner_ID;
	}
	
	private int getProduct_ID(String prodCode){
		
		int M_Product_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(
				"select M_Product_ID from M_Product where upper(value) ='"+prodCode.toUpperCase() +"' and ad_client_id="+AD_Client_ID
				);
		System.out.println("decisiondate sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				M_Product_ID=rs1.getInt(1);
				System.out.println();
			}
		rs1.close();
		pstmt1.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return M_Product_ID;
	}
	
	private int getRegion_ID(String rcode){
		
		int C_SalesRegion_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "select C_SalesRegion_ID from C_SalesRegion where isSummary='Y' and upper(name) like '"+rcode.toUpperCase() +"%'");
		
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_SalesRegion_ID=rs1.getInt(1);
				System.out.println();
			}
		rs1.close();
		pstmt1.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_SalesRegion_ID;
	}
		
	 public int getMaxInbox_ID(){
		String sql =null;
		int max_inboxID=0;
				
		sql="Select max(inbox_id) from T_salesforecast ";
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				max_inboxID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
		return max_inboxID;
	 }

}
					

	 
