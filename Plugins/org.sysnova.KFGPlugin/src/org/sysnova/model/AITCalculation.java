/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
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
package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProduct;
import org.compiere.model.MTax;
import org.compiere.model.MTaxCategory;
import org.compiere.util.*;



/**
 *	AIT Calculation during invoice
 *
 *  @author Shusmita on 5th Nov 2013
 *  @version 
 *
 */
public class AITCalculation extends MInvoice
{

	public AITCalculation(Properties ctx, int C_Invoice_ID, String trxName) {
		super(ctx, C_Invoice_ID, trxName);

	}

	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(AITCalculation.class);
	private MTax[]			m_childTaxes = null;
	//private MInvoiceTax[]	m_taxes;
	

	public BigDecimal calculateTotalAIT(boolean isReversal,String DocTypeName)
	{
		
		/**
		 * Rifat added for checking isSOTrx
		 * Date 08-07-15 
		 */
		if(isSOTrx()){
			return Env.ZERO;
		}
		//Rifat End
		MBPartner bp = new MBPartner (getCtx(), getC_BPartner_ID(), get_TrxName());
		
		int bpid = bp.getC_BPartner_ID(); 
		int orgid = getAD_Org_ID();
		int client = getAD_Client_ID();
		Timestamp invd = getDateInvoiced();
		BigDecimal purchaseamt = Env.ZERO;//getTota
		BigDecimal gtotal = Env.ZERO;//getGrandTotal();
		BigDecimal ait = Env.ZERO;//gtotal.subtract(purchaseamt);
		BigDecimal TaxAmt = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		ResultSet rs=null;
		ResultSet rs2=null;
		Integer taxID;
		BigDecimal PriceActual = Env.ZERO;
		BigDecimal deduction = Env.ZERO;
		BigDecimal vatdeduction = Env.ZERO;
		BigDecimal aitAmt = Env.ZERO;
		BigDecimal totalPurchaseAmount = Env.ZERO;
		BigDecimal totalVatDeducted = Env.ZERO;
		Integer check = 0;
		Integer c_BPartner_AIT_ID = 0;
		Integer inv_id=0;
		//Integer inv_id = getReversal_ID();
		String status = getDocStatus();
		BigDecimal b = Env.ZERO;
		int C_TaxCategory_ID=0;
		String desc=null;
		BigDecimal aitRate = Env.ZERO;
		BigDecimal vat=Env.ZERO;
		
		
		int year = invd.getYear() + 1900;
		int month = invd.getMonth() +1;
		int year1;
		String finyr = null;

		if (month != ' ')
		{
			if (month>6)
			{
				year1 = invd.getYear() + 1+ 1900;
				finyr = year + "-" + year1;
			}
			else
			{
				year1 = invd.getYear() - 1 + 1900;
				finyr = year1 + "-" + year;
			}
		}
		
		MInvoiceLine[] lines1 = getLines(false);
		for (int i = 0; i < lines1.length; i++)
		{
			MInvoiceLineExt line = new MInvoiceLineExt (getCtx(), lines1[i].get_ID(), get_TrxName());
			//PriceActual = line.getPriceActual(); 
			if (DocTypeName.compareTo("AP CreditMemo")==0)
				PriceActual=line.getLineNetAmt().negate(); 
			else
				PriceActual=line.getLineNetAmt();;
			
			taxID = line.getC_Tax_ID();
			MTax tax = new MTax (getCtx(), taxID, get_TrxName());
			String taxName = tax.getName();
			vat=Env.ZERO;
			
			String taxid="";
			int M_Product_ID=line.getM_Product_ID();
			if(M_Product_ID<1){
				continue; // Stop Service AIT For not giving Decision Date 29 Aug 2016
			}
			if(M_Product_ID<1){
				// continue; // Rifat Blocked for New AIT(TDS) For Service.
				// When Product not found, check charge for Service AIT
				
				/**
				 * Rifat 
				 * Date 04 Aug 2016
				 * Create New AIT(TDS) For Service
				 */
				int C_Charge_ID=0;
				C_Charge_ID=line.getC_Charge_ID();
				if(C_Charge_ID<1){
					continue;
				}
				if (taxName.compareTo("AIT")==0){

					PriceActual=line.getLineNetAmt();
					if(isReversal){
						PriceActual=PriceActual.negate();
					}
					BigDecimal rate=Env.ZERO;
					StringBuffer sql1 = new StringBuffer("");	
					sql1 = new StringBuffer("");
					sql1.append(" select COALESCE(rate,0) from T_ServiceTDS" +
							" where C_Charge_ID="+C_Charge_ID +
							" AND isActive='Y' AND AD_Client_ID="+line.getAD_Client_ID() +
							" and TRUNC(ValidFrom)<='" +getDateAcct()+
							"' and baseamt <="+PriceActual +
							" order by ValidFrom DESC ");
					
					log.fine("InvSQL=" + sql1.toString());
					
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
						ResultSet rs1 = pstmt.executeQuery();
						if (rs1.next())
						{
							rate=rs1.getBigDecimal(1);

						}
					rs1.close();
					pstmt.close();
					}
					catch (SQLException ex)
					{
						log.log(Level.SEVERE, sql.toString(), ex);
					}		
					if(rate.signum()!=1){
						continue;
					}
					//rate=rate.negate();
					BigDecimal lineTotalAmt=Env.ZERO;
					BigDecimal serviceTDS=Env.ZERO;
					BigDecimal ONEHUNDRED = new BigDecimal(100);
					BigDecimal multiplier = rate.divide(ONEHUNDRED, getPrecision(), RoundingMode.HALF_UP);
					serviceTDS=line.getLineNetAmt().multiply(multiplier);
					aitAmt=aitAmt.add(serviceTDS);
					serviceTDS=serviceTDS.negate();// Tax Amount deduct from TotalLine Amt
					lineTotalAmt=line.getLineNetAmt().add(serviceTDS);
					line.setTaxAmt(serviceTDS);
					line.setLineTotalAmt(lineTotalAmt);
					Boolean is_Save=line.save();
					if(is_Save==false)
						throw new AdempiereException("Service Tax amount not Saved in C_InvoiceLine");

				}
				continue;
				//End Rifat Create New AIT(TDS) For Service
			}
			MProduct prd = new MProduct (getCtx(), M_Product_ID, get_TrxName());
			C_TaxCategory_ID=prd.getC_TaxCategory_ID();
			
			// For AIT Calculation AP CreditMemo not calculated when invoice live have Product.
			if(getC_DocTypeTarget().getName().compareTo("AP CreditMemo")==0 ){
				continue;
			}
			/**
			 * Rifat Added 24 Feb 2017
			 * Mail: Service product AIT/TDS deducted by supplier
			 */
			if(prd.getProductType().equalsIgnoreCase(MProduct.PRODUCTTYPE_Service))
	        {
				continue;
	        }
			//End Rifat Added 24 Feb 2017

			/**
			 * Rifat block 28 dec 2016
			 * dont know why written this
			 *  
			if(tax.getName().compareTo("AIT")==0){
				if(!prd.getName().contains("AIT")){
					continue;
				}
			}
			*/
			MTaxCategory TaxCategory = new MTaxCategory (getCtx(), C_TaxCategory_ID, get_TrxName());
			if(!TaxCategory.getName().contains("AIT"))
			{
				continue;
			}
			PreparedStatement pstmt=null;
			ResultSet rs1=null;
			
			//Find Product Vat Rate
			PreparedStatement pstmt3=null;
			ResultSet rs3=null;
			BigDecimal VatRate=Env.ZERO;
			try
			{
				
				String sql3 =" Select COALESCE (rate,0) from T_VatRate" +
						" where M_Product_ID="+M_Product_ID+
						" and isActive='Y' AND AD_Client_ID="+line.getAD_Client_ID() +
						" AND TRUNC(ValidFrom)<='" +getDateAcct()+
						"' order by ValidFrom DESC";
				pstmt3 = DB.prepareStatement(sql3, null);
				rs3 = pstmt3.executeQuery();
				if (rs3.next())
				{
					VatRate = rs3.getBigDecimal(1);
					
				}
				
				rs3.close();
				pstmt3.close();
			}
	    	
		    catch (Exception e){
			log.severe("main - " + e);
		    }
			finally
			{ 
				DB.close(rs3, pstmt3);
				rs3 = null; pstmt3 = null; 

			}  
			BigDecimal purchaseamtforbp=Env.ZERO;
			// END fIND vATE RATE
			if (taxName.compareTo("AIT")==0)
			{	
				purchaseamtforbp=Env.ZERO;
				taxid=getADOrgTaxID(getAD_Org_ID());
				sql = new StringBuffer("");
				sql.append( "select c_BPartner_AIT_ID,financial_year,deduction,purchase_amt,COALESCE(CumulatedVatAmt,0) from c_BPartner_AIT " +
						" where financial_year ='"+finyr+"'" +
						" and c_bpartner_id ='"+getC_BPartner_ID()+"'" +
						" and org_taxid ='"+taxid+"'"+
						" and c_taxcategory_id='"+C_TaxCategory_ID+"'"); 
				//System.out.println(sql);
				try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
					
					if(rs.next())
					{
						
						rs1=null;
						Integer Tx_ID = 0;
						c_BPartner_AIT_ID = rs.getInt(1);
						//purchaseamt = PriceActual.add(purchaseamt);
						purchaseamt = PriceActual;

						deduction = rs.getBigDecimal(3);
						vatdeduction = rs.getBigDecimal(5);
						b = deduction;
						//a = a.add(ait);
						purchaseamtforbp=rs.getBigDecimal(4);
						totalPurchaseAmount = rs.getBigDecimal(4);
						totalPurchaseAmount = totalPurchaseAmount.add(purchaseamt);
						sql = new StringBuffer("");
						sql.append("select c_taxcategory_id,description from c_taxcategory where c_taxcategory_id= " +C_TaxCategory_ID );
						
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs1 = pstmt.executeQuery();
						if(rs1.next())
						{
							Tx_ID = rs1.getInt(1);
							desc=rs1.getString(2);
							//System.out.println("Tax_ID " +Tx_ID);
							//System.out.println("Description " +desc);
						}
						// Check range of amount from Description of C_TaxCategory
						if(desc != null)
						{
						String[] part1=desc.split(";");
						int d=part1.length;
						for(int j=0;j<part1.length && !isReversal;j++)
						{
							String s=part1[j];
							String[] s2=s.split(",");
							if(s.contains(","))
							{
								StringTokenizer s5=new StringTokenizer(s, ",");
								//if(s5.hasMoreTokens())
								//{
								String r1=s5.nextToken();								
								String r=s5.nextToken();
								StringTokenizer s6=new StringTokenizer(r, " ");
								String r2=s6.nextToken();
								String rt=s6.nextToken();
								BigDecimal range1=new BigDecimal(r1);
								BigDecimal range2=new BigDecimal(r2);
								BigDecimal rate=new BigDecimal(rt);
								//System.out.println("Description part " +s);
								//System.out.println("1st Range : " +range1);
								//System.out.println("2nd Range : " +range2);
								//System.out.println("Rate : " +rate);
								//int d1=totalPurchaseAmount.compareTo(range1);
								//int d2=totalPurchaseAmount.compareTo(range2);
								if(totalPurchaseAmount.compareTo(range1) < 0){
									//System.out.println("PurchaseAmt "+totalPurchaseAmount);
									//System.out.println("Rate : " +rate);
									aitRate=Env.ZERO;
									break;
								}
								if((totalPurchaseAmount.compareTo(range1) > 0) && (totalPurchaseAmount.compareTo(range2) <= 0) ){
									//System.out.println("PurchaseAmt "+totalPurchaseAmount);
									//System.out.println("Rate : " +rate);
									aitRate=rate;
									break;
								}							
							}
							else
							{
								StringTokenizer s6=new StringTokenizer(s, " ");
								String r2=s6.nextToken();
								String rt=s6.nextToken();
								BigDecimal range=new BigDecimal(r2);
								BigDecimal rate=new BigDecimal(rt);
								//System.out.println("Description part " +s);
								//System.out.println("Last Range : " +range);
								//System.out.println("Rate : " +rate);
								int d1=totalPurchaseAmount.compareTo(range);
								if((totalPurchaseAmount.compareTo(range) > 0))
								{
									//System.out.println("PurchaseAmt "+totalPurchaseAmount);
									//System.out.println("Rate : " +rate);
									aitRate=rate;
									break;
								}
							}
						}
						
						//if (tax.isSummary())
					//	{
							MTax[] cTaxes = getChildTaxes(tax.getC_Tax_ID());	//	Multiple taxes
							for (int j = 0; j < cTaxes.length; j++)
							{
								MTax cTax = cTaxes[j];
								Integer TId = 0;
//								Tid = iTax.getC_Tax_ID();
								MTax tax1 = new MTax (getCtx(), cTax.getC_Tax_ID(), get_TrxName());
								String taxName1 = tax1.getName();
								BigDecimal taxAmt = Env.ZERO;
								if (taxName1.contains("VAT"))
								{
									MTax ntax = new MTax (getCtx(), tax1.getC_Tax_ID(), get_TrxName());
								    vat=ntax.calculateTax(PriceActual,isTaxIncluded(), getPrecision());
								}
						    }
					//	}
						
						//MTax ntax = new MTax (getCtx(), Tx_ID, get_TrxName());
						//vat=ntax.calculateTax(PriceActual,isTaxIncluded(), getPrecision());
						//ait = ntax.calculateTax(a1,isTaxIncluded(), getPrecision());
						if(!isReversal){
							ait = calculateAIT(totalPurchaseAmount, aitRate , getPrecision());
							TaxAmt = ait.subtract(deduction);
							deduction = deduction.add(TaxAmt);
							aitAmt=aitAmt.add(TaxAmt);
							
							//BigDecimal txAmnt=vat.add(TaxAmt);
							BigDecimal txAmnt=vat.subtract(TaxAmt);
							//BigDecimal lineTotalAmt=line.getLineNetAmt().add(txAmnt);
							BigDecimal lineTotalAmt=Env.ZERO;
							//if (DocTypeName.compareTo("AP CreditMemo")==0)
							//	lineTotalAmt=line.getLineNetAmt().negate().add(vat);
							//else
								lineTotalAmt=line.getLineNetAmt().add(vat);
							//BigDecimal lineTotalAmt1=line.getLineTotalAmt();
							line.setTaxAmt(txAmnt);
							line.setLineTotalAmt(lineTotalAmt);
							line.setDescription(line.getDescription()+" || TOTAL PreAIT Amount: "+purchaseamtforbp);

							Boolean is_Save=line.save();
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
						}
						else{
							
							TaxAmt = line.getTaxAmt().negate();
							
							deduction = deduction.add(TaxAmt);
							aitAmt=aitAmt.add(TaxAmt);
							
							//BigDecimal txAmnt=vat.add(TaxAmt);
							BigDecimal txAmnt=vat.subtract(TaxAmt);
							//BigDecimal lineTotalAmt=line.getLineNetAmt().add(txAmnt);
							BigDecimal lineTotalAmt=Env.ZERO;
							//if (DocTypeName.compareTo("AP CreditMemo")==0)
							//	lineTotalAmt=line.getLineNetAmt().negate().add(vat);
							//else
								lineTotalAmt=line.getLineNetAmt().add(vat);
							//BigDecimal lineTotalAmt1=line.getLineTotalAmt();
							/**
							 * Rifat 24 may 2017
							 * Product AIT has Standard but it should be AIT_rate
							 * In that case for reverse Product should be no AIT calculation 
							 * and should not update custom table C_BPartner_AIT for previous Product Standard AIT 
							 * From S. M. Reza- AIT related invoice reversal concept
							 */
							if(TaxAmt.compareTo(Env.ZERO)==0){
								line.setDescription(line.getDescription()+" ||Rev: May Product is under standard AIT." +
											" For this resone in original invoice no AIT calculation found");
								Boolean is_Save=line.save();
								if(is_Save==false)
									throw new AdempiereException("Tax amount not updated in C_InvoiceLine ");
								continue;
							} //end  Rifat 24 may 2017
							line.setTaxAmt(txAmnt);
							line.setLineTotalAmt(lineTotalAmt);
							line.setDescription(line.getDescription()+" ||Rev: "+purchaseamtforbp);
							Boolean is_Save=line.save();
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
						}
						check = 1;
						}
					}
					else
					{
						///////////new bpartner//////////////////
					 rs1=null;
						Integer Tx_ID = 0;
						//purchaseamt = PriceActual.add(purchaseamt);
						purchaseamt = PriceActual;
						totalPurchaseAmount = purchaseamt;
						deduction=Env.ZERO;
						sql = new StringBuffer("");
						sql.append("select c_taxcategory_id,description from c_taxcategory where c_taxcategory_id= " +C_TaxCategory_ID );
						
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs1 = pstmt.executeQuery();
						
						if(rs1.next())
						{
							Tx_ID = rs1.getInt(1);
							desc=rs1.getString(2);
							//System.out.println("Tax_ID " +Tx_ID);
							//System.out.println("Description " +desc);
						}
						
						// added by shusmita to check range of amount 
						if(desc != null)
						{
						String[] part1=desc.split(";");
						
						int d=part1.length;
						for(int j=0;j<part1.length;j++)
						{
							String s=part1[j];
							String[] s2=s.split(",");
							if(s.contains(","))
							{
							StringTokenizer s5=new StringTokenizer(s, ",");
							//if(s5.hasMoreTokens())
							//{
							String r1=s5.nextToken();								
							String r=s5.nextToken();
							StringTokenizer s6=new StringTokenizer(r, " ");
							
							String r2=s6.nextToken();
							String rt=s6.nextToken();
							BigDecimal range1=new BigDecimal(r1);
							BigDecimal range2=new BigDecimal(r2);
							BigDecimal rate=new BigDecimal(rt);
							//System.out.println("Description part " +s);
							//System.out.println("1st Range : " +range1);
							//System.out.println("2nd Range : " +range2);
							//System.out.println("Rate : " +rate);
							int d1=totalPurchaseAmount.compareTo(range1);
							int d2=totalPurchaseAmount.compareTo(range2);
							//int c=range2.intValueExact();
							
							if(totalPurchaseAmount.compareTo(range1) < 0){
								//System.out.println("PurchaseAmt "+totalPurchaseAmount);
								//System.out.println("Rate : " +rate);
								aitRate=Env.ZERO;
								break;
							}
							
							if((totalPurchaseAmount.compareTo(range1) > 0) && (totalPurchaseAmount.compareTo(range2) <= 0) ){
								//System.out.println("PurchaseAmt "+totalPurchaseAmount);
								//System.out.println("Rate : " +rate);
								aitRate=rate;
								break;
							}							
							
							}
							else
							{
								
								StringTokenizer s6=new StringTokenizer(s, " ");
								
								String r2=s6.nextToken();
								String rt=s6.nextToken();
								BigDecimal range=new BigDecimal(r2);
								BigDecimal rate=new BigDecimal(rt);
								//System.out.println("Description part " +s);
								//System.out.println("Last Range : " +range);
								//System.out.println("Rate : " +rate);
								int d1=totalPurchaseAmount.compareTo(range);
								if((totalPurchaseAmount.compareTo(range) > 0)){
									//System.out.println("PurchaseAmt "+totalPurchaseAmount);
									//System.out.println("Rate : " +rate);
									aitRate=rate;
									break;
								
							}
							
							}
						}
						}
												
							//if (tax.isSummary())
							//{
								MTax[] cTaxes = getChildTaxes(tax.getC_Tax_ID());	//	Multiple taxes
								for (int j = 0; j < cTaxes.length; j++)
								{
									MTax cTax = cTaxes[j];
									Integer TId = 0;
//									Tid = iTax.getC_Tax_ID();
									MTax tax1 = new MTax (getCtx(), cTax.getC_Tax_ID(), get_TrxName());
									String taxName1 = tax1.getName();
									BigDecimal taxAmt = Env.ZERO;
									if (taxName1.contains("VAT"))
									{
										MTax ntax = new MTax (getCtx(), tax1.getC_Tax_ID(), get_TrxName());
									    vat=ntax.calculateTax(PriceActual,isTaxIncluded(), getPrecision());
									}
							    }
							//}
						//ait = ntax.calculateTax(a1,isTaxIncluded(), getPrecision());
						ait = calculateAIT(totalPurchaseAmount, aitRate , getPrecision());
						TaxAmt = ait.subtract(deduction);
						deduction = deduction.add(TaxAmt);
						aitAmt=aitAmt.add(TaxAmt);
						//System.out.println( "AIM Amount :::::  "+aitAmt);
						//BigDecimal txAmnt=vat.add(TaxAmt);
						BigDecimal txAmnt=vat.subtract(TaxAmt);
						BigDecimal lineTotalAmt=Env.ZERO;
						//if (DocTypeName.compareTo("AP CreditMemo")==0)
						//	lineTotalAmt=line.getLineNetAmt().negate().add(vat);
						//else
							lineTotalAmt=line.getLineNetAmt().add(vat);
						line.setTaxAmt(txAmnt);
						line.setLineTotalAmt(lineTotalAmt);
						line.setDescription(line.getDescription()+" || TOTAL PreAIT Amount: "+purchaseamtforbp);
						Boolean is_Save=line.save();
						if(is_Save==false)
							throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
						check = 2;

					}
					rs1.close();
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					
					e.printStackTrace();

				}
				finally
				{
					DB.close(rs, pstmt);	
					DB.close(rs1, pstmt);
				}
				if(check == 1)
				{
					X_C_BPartner_AIT CBpAit = new X_C_BPartner_AIT(getCtx(),c_BPartner_AIT_ID,get_TrxName());
					CBpAit.setDeduction(deduction);
					CBpAit.setPurchase_Amt(totalPurchaseAmount);
					Boolean is_Save=CBpAit.save();
					if(is_Save==false)
						throw new AdempiereException("Deduction and Total purchase amount not updated in C_BPartner_AIT");

				}
				else if (check == 2)
				{
					//System.out.println("---------2nd------");
					X_C_BPartner_AIT CBpAit = new X_C_BPartner_AIT(getCtx(),0,get_TrxName());
					//CBpAit.setAD_Client_ID(client);
					CBpAit.setC_BPartner_ID(bpid);
					CBpAit.setFinancial_Year(finyr);
					CBpAit.setDeduction(deduction);
					CBpAit.setPurchase_Amt(totalPurchaseAmount);
					CBpAit.setC_TaxCategory_ID(C_TaxCategory_ID);
					CBpAit.setOrg_TaxID(taxid);

					Boolean is_Save=CBpAit.save();
					if(is_Save==false)
						throw new AdempiereException("Data not inserted in C_BPartner_AIT");

				}	
			}
			if (taxName.compareTo("VAT & AIT Excluded")==0)
			{			
				purchaseamtforbp=Env.ZERO;
				taxid=getADOrgTaxID(getAD_Org_ID());
				sql = new StringBuffer("");
				sql.append( " Select c_BPartner_AIT_ID,financial_year,deduction,purchase_amt, COALESCE(CumulatedVatAmt,0) " +
						" from c_BPartner_AIT " +
						" where financial_year ='"+finyr+"'" +
						" and c_bpartner_id ='"+getC_BPartner_ID()+"'" +
						" and org_taxid ='"+taxid+"'"+
						" and c_taxcategory_id='"+C_TaxCategory_ID+"'"); 
				//System.out.println(sql);
				try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
					
					if(rs.next())
					{
						aitAmt=Env.ZERO;
						rs1=null;
						Integer Tx_ID = 0;
						c_BPartner_AIT_ID = rs.getInt(1);
						//purchaseamt = PriceActual.add(purchaseamt);
						purchaseamt = PriceActual;
						purchaseamtforbp=rs.getBigDecimal(4);
						deduction = rs.getBigDecimal(3);
						vatdeduction = rs.getBigDecimal(5);
						b = deduction;
						//a = a.add(ait);
						totalPurchaseAmount = rs.getBigDecimal(4);
						BigDecimal preTotalinvoiveAmount=rs.getBigDecimal(4);
						
						sql = new StringBuffer("");
						sql.append("select c_taxcategory_id,description from c_taxcategory" +
								" where c_taxcategory_id= " +C_TaxCategory_ID );
						
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs1 = pstmt.executeQuery();
						if(rs1.next())
						{
							Tx_ID = rs1.getInt(1);
							desc=rs1.getString(2);
						}
						// Check range of amount from Description of C_TaxCategory
						BigDecimal lineTotalAmt=Env.ZERO;
						BigDecimal newTotalinvoiveAmount=Env.ZERO;
						BigDecimal ONEHUNDRED = new BigDecimal(100);
						if(!isReversal){
							totalPurchaseAmount = totalPurchaseAmount.add(purchaseamt);
							if(desc != null)
							{
								aitRate=getAITRate(totalPurchaseAmount,desc);
								BigDecimal totalTdsVds=aitRate.add(VatRate);
								ONEHUNDRED = new BigDecimal(100);
								totalTdsVds=ONEHUNDRED.subtract(totalTdsVds);
								newTotalinvoiveAmount=totalPurchaseAmount.multiply(ONEHUNDRED);
								newTotalinvoiveAmount = newTotalinvoiveAmount.divide(totalTdsVds, getPrecision(),
										RoundingMode.HALF_UP);
								
								//new line total
								aitRate=getAITRate(newTotalinvoiveAmount,desc);
								totalTdsVds=aitRate.add(VatRate);
	 							ONEHUNDRED = new BigDecimal(100);
	 							totalTdsVds=ONEHUNDRED.subtract(totalTdsVds);
								newTotalinvoiveAmount=totalPurchaseAmount.multiply(ONEHUNDRED);
								newTotalinvoiveAmount = newTotalinvoiveAmount.divide(totalTdsVds, getPrecision(),
										RoundingMode.HALF_UP);
								
							}
							
							MTax[] cTaxes = getChildTaxes(tax.getC_Tax_ID());	//	Multiple taxes
							for (int j = 0; j < cTaxes.length; j++)
							{
								MTax cTax = cTaxes[j];
								Integer TId = 0;
//									Tid = iTax.getC_Tax_ID();
								MTax tax1 = new MTax (getCtx(), cTax.getC_Tax_ID(), get_TrxName());
								String taxName1 = tax1.getName();
								BigDecimal taxAmt = Env.ZERO;
								if (taxName1.contains("VAT"))
								{
									MTax ntax = new MTax (getCtx(), tax1.getC_Tax_ID(), get_TrxName());
								    vat=ntax.calculateTax(PriceActual,isTaxIncluded(), getPrecision());
								}
						    }
						}
						
						
						if(!isReversal)
						{
							ait = calculateAIT(newTotalinvoiveAmount, aitRate , getPrecision());
							BigDecimal VatAmt=Env.ZERO;
							BigDecimal totalVatAmt=Env.ZERO;
							TaxAmt = ait.subtract(deduction);
							deduction = deduction.add(TaxAmt);
							aitAmt=aitAmt.add(TaxAmt);
							BigDecimal txAmnt=vat.subtract(TaxAmt);
							
							
							if(VatRate.compareTo(Env.ZERO)==1)
							{
								totalVatAmt=newTotalinvoiveAmount.multiply(VatRate);
								ONEHUNDRED = new BigDecimal(100);
								totalVatAmt=totalVatAmt.divide(ONEHUNDRED, getPrecision(),
										RoundingMode.HALF_UP);
								
								//---------Find previous vat---------
								VatAmt=totalVatAmt.subtract(vatdeduction);
								vatdeduction=vatdeduction.add(VatAmt);
								
							}
							lineTotalAmt=PriceActual.add(VatAmt).add(aitAmt);
 							VatAmt=VatAmt.negate();
							
							line.setTaxAmt(txAmnt);
							line.setLineTotalAmt(lineTotalAmt);
							line.setLineNetAmt(lineTotalAmt);
							line.setPrice(lineTotalAmt.divide(line.getQtyInvoiced(), getPrecision(),
									RoundingMode.HALF_UP));
							line.setVatAmt(VatAmt);
							line.setDescription(line.getDescription()+" || TOTAL PreAIT Amount: "+purchaseamtforbp);
							Boolean is_Save=line.save(get_TrxName());
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
						}
						else
						{
							
							TaxAmt = line.getTaxAmt().negate();
							deduction = deduction.add(TaxAmt);
							aitAmt=aitAmt.add(TaxAmt);
							vatdeduction=vatdeduction.add(line.getVatAmt().negate());
							BigDecimal totalAmount=line.getLineTotalAmt().add(line.getTaxAmt());
							totalAmount=totalAmount.add(line.getVatAmt());;
							totalPurchaseAmount=totalPurchaseAmount.add(totalAmount);
							/**
							 * Rifat 24 may 2017
							 * Product AIT has Standard but it should be AIT_rate
							 * In that case for reverse Product should be no AIT calculation 
							 * and should not update custom table C_BPartner_AIT for previous Product Standard AIT 
							 * From S. M. Reza- AIT related invoice reversal concept
							 */
							if(TaxAmt.compareTo(Env.ZERO)==0){
								line.setDescription(line.getDescription()+" ||Rev: May Product is under standard AIT." +
											" For this resone in original invoice no AIT calculation found");
								Boolean is_Save=line.save();
								if(is_Save==false)
									throw new AdempiereException("Tax amount not updated in C_InvoiceLine ");
								continue;
							} //end  Rifat 24 may 2017
							line.setDescription(line.getDescription()+" ||Rev: "+purchaseamtforbp);
							Boolean is_Save=line.save(get_TrxName());
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");

							/*
							BigDecimal txAmnt=vat.subtract(TaxAmt);
							BigDecimal VatAmt= line.getVatAmt().negate();
							line.setVatAmt(VatAmt);
							lineTotalAmt=Env.ZERO;
							lineTotalAmt=line.getLineNetAmt().add(vat);
							//BigDecimal lineTotalAmt1=line.getLineTotalAmt();
							line.setTaxAmt(txAmnt);
							line.setLineTotalAmt(lineTotalAmt);
							Boolean is_Save=line.save();
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
							
							
							
							lineTotalAmt=PriceActual.add(VatAmt).add(aitAmt);
							VatAmt=VatAmt.negate();
							
							line.setTaxAmt(txAmnt);
							line.setLineTotalAmt(lineTotalAmt);
							line.setLineNetAmt(lineTotalAmt);
							line.setPrice(lineTotalAmt.divide(line.getQtyInvoiced(), getPrecision(),
										BigDecimal.ROUND_HALF_UP));
							line.setVatAmt(VatAmt);
							Boolean is_Save=line.save(get_TrxName());
							if(is_Save==false)
								throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
								*/
						}
						check = 1;
					}
					else
					{
						///////////new bpartner 1st AIT Invoice//////////////////
					 rs1=null;
						Integer Tx_ID = 0;
						//purchaseamt = PriceActual.add(purchaseamt);
						purchaseamt = PriceActual;
						totalPurchaseAmount = purchaseamt;
						deduction=Env.ZERO;
						sql = new StringBuffer("");
						sql.append("select c_taxcategory_id,description from c_taxcategory" +
								" where c_taxcategory_id= " +C_TaxCategory_ID );
						
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs1 = pstmt.executeQuery();
						
						if(rs1.next())
						{
							Tx_ID = rs1.getInt(1);
							desc=rs1.getString(2);
							//System.out.println("Tax_ID " +Tx_ID);
							//System.out.println("Description " +desc);
						}
						
						// added by shusmita to check range of amount 
						//BigDecimal totalinvoiveAmount=PriceActual;
						if(desc != null)
						{
							aitRate=getAITRate(totalPurchaseAmount,desc);
							
							BigDecimal totalTdsVds=aitRate.add(VatRate);
							BigDecimal ONEHUNDRED = new BigDecimal(100);
							totalTdsVds=ONEHUNDRED.subtract(totalTdsVds);
							BigDecimal newTotalinvoiveAmount=PriceActual.multiply(ONEHUNDRED);
							newTotalinvoiveAmount = newTotalinvoiveAmount.divide(totalTdsVds, getPrecision(),
									RoundingMode.HALF_UP);
							aitRate=getAITRate(newTotalinvoiveAmount,desc);
							
							//new line total
							totalTdsVds=aitRate.add(VatRate);
							ONEHUNDRED = new BigDecimal(100);
							totalTdsVds=ONEHUNDRED.subtract(totalTdsVds);
							newTotalinvoiveAmount=PriceActual.multiply(ONEHUNDRED);
							newTotalinvoiveAmount = newTotalinvoiveAmount.divide(totalTdsVds, getPrecision(),
									RoundingMode.HALF_UP);
							totalPurchaseAmount=newTotalinvoiveAmount;
						}
						MTax[] cTaxes = getChildTaxes(tax.getC_Tax_ID());	//	Multiple taxes
						for (int j = 0; j < cTaxes.length; j++)
						{
							MTax cTax = cTaxes[j];
							Integer TId = 0;
//									Tid = iTax.getC_Tax_ID();
							MTax tax1 = new MTax (getCtx(), cTax.getC_Tax_ID(), get_TrxName());
							String taxName1 = tax1.getName();
							BigDecimal taxAmt = Env.ZERO;
							if (taxName1.contains("VAT"))
							{
								MTax ntax = new MTax (getCtx(), tax1.getC_Tax_ID(), get_TrxName());
							    vat=ntax.calculateTax(PriceActual,isTaxIncluded(), getPrecision());
							}
					    }
								
						ait = calculateAIT(totalPurchaseAmount, aitRate , getPrecision());
						BigDecimal VatAmt=Env.ZERO;
						if(VatRate.compareTo(Env.ZERO)==1){
							VatAmt=totalPurchaseAmount.multiply(VatRate);
							BigDecimal ONEHUNDRED = new BigDecimal(100);
							VatAmt=VatAmt.divide(ONEHUNDRED, getPrecision(),
									RoundingMode.HALF_UP);
							vatdeduction=vatdeduction.add(VatAmt);
						}
						
						TaxAmt = ait.subtract(deduction);
						deduction = deduction.add(TaxAmt);
						aitAmt=aitAmt.add(TaxAmt);
						
						BigDecimal txAmnt=vat.subtract(TaxAmt);
						BigDecimal lineTotalAmt=Env.ZERO;
						lineTotalAmt=totalPurchaseAmount.add(vat);
						
						VatAmt=VatAmt.negate();
						line.setTaxAmt(txAmnt);
						line.setLineTotalAmt(lineTotalAmt);
						line.setLineNetAmt(lineTotalAmt);
						line.setPrice(totalPurchaseAmount.divide(line.getQtyInvoiced(), getPrecision(),
								RoundingMode.HALF_UP));
						line.setVatAmt(VatAmt);
						line.setDescription(line.getDescription()+" || TOTAL PreAIT Amount: "+purchaseamtforbp);
						Boolean is_Save=line.save(get_TrxName());
						if(is_Save==false)
							throw new AdempiereException("Tax amount not updated in C_InvoiceLine");
						check = 2;

					}
					rs1.close();
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					
					e.printStackTrace();

				}
				finally
				{
					DB.close(rs, pstmt);	
					DB.close(rs1, pstmt);
				}
				if(check == 1)
				{
					X_C_BPartner_AIT CBpAit = new X_C_BPartner_AIT(getCtx(),c_BPartner_AIT_ID,get_TrxName());
					CBpAit.setDeduction(deduction);
					CBpAit.setPurchase_Amt(totalPurchaseAmount);
					CBpAit.setCumulatedVatAmt(vatdeduction);
					Boolean is_Save=CBpAit.save();
					if(is_Save==false)
						throw new AdempiereException("Deduction and Total purchase amount not updated in C_BPartner_AIT");

				}
				else if (check == 2)
				{
					//System.out.println("---------2nd------");
					X_C_BPartner_AIT CBpAit = new X_C_BPartner_AIT(getCtx(),0,get_TrxName());
				//	CBpAit.setAD_Client_ID(client);
					CBpAit.setC_BPartner_ID(bpid);
					CBpAit.setFinancial_Year(finyr);
					CBpAit.setDeduction(deduction);
					CBpAit.setCumulatedVatAmt(vatdeduction);
					CBpAit.setPurchase_Amt(PriceActual);
					CBpAit.setC_TaxCategory_ID(C_TaxCategory_ID);
					CBpAit.setOrg_TaxID(taxid);

					Boolean is_Save=CBpAit.save();
					if(is_Save==false)
						throw new AdempiereException("Data not inserted in C_BPartner_AIT");

				}	
			}	
		}
		return aitAmt;
		
	}
	
	public BigDecimal getAITRate(BigDecimal totalPurchaseAmount,String desc){

		BigDecimal aitRate=Env.ZERO;
		String[] part1=desc.split(";");
		
		int d=part1.length;
		for(int j=0;j<part1.length;j++)
		{
			String s=part1[j];
			String[] s2=s.split(",");
			if(s.contains(","))
			{
			StringTokenizer s5=new StringTokenizer(s, ",");
			//if(s5.hasMoreTokens())
			//{
			String r1=s5.nextToken();								
			String r=s5.nextToken();
			StringTokenizer s6=new StringTokenizer(r, " ");
			
			String r2=s6.nextToken();
			String rt=s6.nextToken();
			BigDecimal range1=new BigDecimal(r1);
			BigDecimal range2=new BigDecimal(r2);
			BigDecimal rate=new BigDecimal(rt);
			//System.out.println("Description part " +s);
			//System.out.println("1st Range : " +range1);
			//System.out.println("2nd Range : " +range2);
			//System.out.println("Rate : " +rate);
			int d1=totalPurchaseAmount.compareTo(range1);
			int d2=totalPurchaseAmount.compareTo(range2);
			//int c=range2.intValueExact();
			
			if(totalPurchaseAmount.compareTo(range1) < 0){
				//System.out.println("PurchaseAmt "+totalPurchaseAmount);
				//System.out.println("Rate : " +rate);
				aitRate=Env.ZERO;
				break;
			}
			
			if((totalPurchaseAmount.compareTo(range1) > 0) && (totalPurchaseAmount.compareTo(range2) <= 0) ){
				//System.out.println("PurchaseAmt "+totalPurchaseAmount);
				//System.out.println("Rate : " +rate);
				aitRate=rate;
				break;
			}							
			
			}
			else
			{
				
				StringTokenizer s6=new StringTokenizer(s, " ");
				
				String r2=s6.nextToken();
				String rt=s6.nextToken();
				BigDecimal range=new BigDecimal(r2);
				BigDecimal rate=new BigDecimal(rt);
				//System.out.println("Description part " +s);
				//System.out.println("Last Range : " +range);
				//System.out.println("Rate : " +rate);
				int d1=totalPurchaseAmount.compareTo(range);
				if((totalPurchaseAmount.compareTo(range) > 0)){
					//System.out.println("PurchaseAmt "+totalPurchaseAmount);
					//System.out.println("Rate : " +rate);
					aitRate=rate;
					break;
				
			}
			
			}
		}
		return aitRate;
	}
		
	/**
	 * 	calculate AIT based on rate
	 */
	public BigDecimal calculateAIT (BigDecimal amount,BigDecimal rate,int scale)
	{
		BigDecimal ONEHUNDRED = new BigDecimal(100);
		//BigDecimal multiplier = rate.divide(ONEHUNDRED, 10, BigDecimal.ROUND_HALF_UP);	
		BigDecimal multiplier = rate.divide(ONEHUNDRED, getPrecision(), RoundingMode.HALF_UP);

		BigDecimal tax = null;		
		tax = amount.multiply (multiplier);
		
		BigDecimal finalTax = tax.setScale(scale, RoundingMode.HALF_UP);
		return finalTax;
	}	//	calculateTax
	
	
	/**
	 * 	Get TaxID of selected Org
	 *	@return taxid
	 */
	private String getADOrgTaxID(int orgID)
	{
		String taxid="";
		StringBuffer sql1 = new StringBuffer("");
		
		sql1.append("select taxid  from ad_orginfo where ad_org_id= "+ orgID);

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{					
					taxid=rs.getString(1);
				}
			rs.close();
			pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql1.toString(), e);
			}
		return taxid;
	}
	
	/**
	 * 	Get child taxes
	 */
	public MTax[] getChildTaxes (int taxID)
	{
		m_childTaxes = null;
		String sql = "SELECT * FROM C_Tax WHERE Parent_Tax_ID=?";
		ArrayList<MTax> list = new ArrayList<MTax>();
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1, taxID);
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
				list.add(new MTax(getCtx(), rs, get_TrxName()));
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		m_childTaxes = new MTax[list.size ()];
		list.toArray (m_childTaxes);
		return m_childTaxes;
	}	//	getChildTaxes

	
}	//	AITCalculation