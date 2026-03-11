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
package org.sysnova.process;

import java.math.*;
import java.sql.*;
import java.util.logging.*;

import org.compiere.model.*;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.*;
//##################### Start: T20 ##################
/* code blocked for unused packages.
import org.python.core.exceptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
*/
//##################### End: T20 ####################


/** This file is for amortization provision adjustment
 *	
 *  @author Shusmita Nahid												
 * 													
 * @Sysnova Information Systems Limited		
 */

public class AmortizationAdjustment extends SvrProcess
{
	
	/**	Organization*/
	private int				m_AD_Org_ID = 0;
	/**	Locator	*/
	private int				m_M_Locator_ID = 0;
	/**	Flock		*/
	private String				m_Flock = "";
	private Timestamp		m_GivenDateValue = null;
	private int				m_Flock_ID = 0;


	/** Effective	*/
	private Timestamp		m_DateValue = null;
	
	String isShort="";
	boolean isEntered=false; 
	String trxName="KFdPrd";
	Trx trx = null;
	BigDecimal qty=Env.ONE;
	int productID=0;
	MProductBOM[] bomLines=null;
	int mProductionID=0;
	Boolean isSave=true;
	String info="";
	int attributesetInstance_ID=0;
	Timestamp minDate=null;
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_Locator_ID"))
				m_M_Locator_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_AttributeValue_ID"))
				m_Flock_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("date1"))
				m_GivenDateValue = (Timestamp)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		if (m_DateValue == null)
			m_DateValue = new Timestamp (System.currentTimeMillis());
	}	//	prepare


	/**
	 *  Perrform process.
	 *  @return Message
	 *  @throws Exception
	 */
	protected String doIt() throws java.lang.Exception
	{
		MAttributeValue flock = new MAttributeValue(Env.getCtx(),m_Flock_ID,null);
		m_Flock=flock.getName();
		System.out.println("Orga ID : "+m_AD_Org_ID);
		System.out.println("Locator ID : "+m_M_Locator_ID);
		BigDecimal acctCrAmt =Env.ZERO;
		BigDecimal acctDrAmt =Env.ZERO;
		BigDecimal diffAmt =Env.ZERO;
		//To get attributesetInstance_ID and minimum production date of egg bird
		getAttributeSetInstanceID(); 
		
		if(attributesetInstance_ID != 0 && minDate != null)
		{
			acctCrAmt=getAmtacctcrFact();  //for egg bird
			acctDrAmt= getacctDrAmt(minDate);  //For meat sell
		}
		System.out.println("Production Cost of Adult Bird : "+acctCrAmt);
		//Timestamp minCDate=getMinDate();  
		/*if(minCDate != null)
		{
			acctDrAmt= getacctDrAmt(minCDate);
		}*/
		System.out.println("Sales Cost of Meat Bird : "+acctDrAmt);
		if(acctCrAmt.compareTo(acctDrAmt) == 1)
		{
			diffAmt=acctCrAmt.subtract(acctDrAmt);
		}
		else
		{
			diffAmt=acctDrAmt.subtract(acctCrAmt);
			//saveGLJournal();

		}
		
		//addLog ("Production Cost of Adult Bird : "+acctCrAmt);
		//addLog ("Cost of Meat Bird : "+acctDrAmt);
			
		return " Difference between production cost and sales cost = "+diffAmt;
		
	}	//	doIt
	
	/*private void saveGLJournal()
	{
		//added by Shusmita for Amortization charge Entry in Gl Journal 

		int mJournalBatch_ID=0;
		int GL_Journal_ID=0;
		String mJournalBatchDocNo="";
		String GL_JournalBatchDocNo="";
		int combination_ID=0;
		int GL_Journalline_ID=0;
		String GL_JournalBatchlineDocNo="";
		String global_Info="";
		try
		{
				boolean isAtLeastOneSelected=false;
				MJournalBatch mJournalBatch=null;
				MJournal mJournal=null;
				MJournalLine mJournalLine=null;
				MJournalLine mJournalLine1=null;
				Timestamp DateTrx=Env.getContextAsDate(Env.getCtx(), "#Date");
				int C_Period_ID= 0; //getPeriodID(DateTrx);
									      
		      if(mJournalBatch_ID<1){
		      	mJournalBatch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
		      	//mJournalBatch.setClientOrg(AD_Client_ID, AD_Org_ID);
		      	mJournalBatch.setPostingType("A");
		      	mJournalBatch.setGL_Category_ID(1000000);//Standard
		      	mJournalBatch.setDateAcct(DateTrx);
		      	mJournalBatch.setDateDoc(DateTrx);
		      	mJournalBatch.setAD_Org_ID(m_AD_Org_ID);
		      	mJournalBatch.setC_DocType_ID(1000000);//GL Journal
		      	mJournalBatch.setC_Period_ID(C_Period_ID);
		    	mJournalBatch.setDocStatus(mJournalBatch.DOCSTATUS_Drafted);
		    	mJournalBatch.setC_Currency_ID(322);//BDT
		    	String AD_user_Name=Env.getContext(Env.getCtx(), "#AD_User_Name");
		      	mJournalBatch.setDescription(DateTrx+"/ Amortization Charge by "+AD_user_Name+" for Production ");
		      	
		      	boolean isSaveSO=mJournalBatch.save();
			
				if(!isSaveSO)
				{
					System.out.println("mJournalBatchDocNo not saved");
					info="Error :Not Saved MJournalBatch";	
					//commitok=false;
				}
				else
				{
					mJournalBatch_ID=mJournalBatch.get_ID();
					mJournalBatchDocNo=mJournalBatch.getDocumentNo();
			      	info=info+"<br> GL Journal Batch Document No : ["+mJournalBatchDocNo+"]\n";
					global_Info="<br> Budget Document No : "+mJournalBatchDocNo;
					
				}
			}
		     else{
		    	 mJournalBatch=new MJournalBatch(Env.getCtx(), mJournalBatch_ID, get_TrxName());
		    	 mJournalBatchDocNo=mJournalBatch.getDocumentNo();
		    	 info=info+"<br> GL Journal Batch Document No : ["+mJournalBatchDocNo+"]\n";
		    	 global_Info="<br> Budget Document No : "+mJournalBatchDocNo;
		      }
			if(mJournalBatch_ID!=0){
				//mJournalBatch=new MJournalBatch(Env.getCtx(), mJournalBatch_ID, trx.getTrxName());
				mJournal=new MJournal(mJournalBatch);
		      	mJournal.setPostingType("A");
		      	mJournal.setGL_Category_ID(1000000);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setAD_Org_ID(m_AD_Org_ID);
				mJournal.setC_DocType_ID(1000000);//GL Journal
				mJournal.setC_Period_ID(C_Period_ID);
				mJournal.setC_Currency_ID(322);//BDT
				mJournal.setGL_JournalBatch_ID(mJournalBatch_ID);
				mJournal.setC_AcctSchema_ID(1000000);//KaziFarmsGroup UN/34 Taka
				//mJournal.setGL_Budget_ID(GL_Budget_ID);
				mJournal.setC_ConversionType_ID(114);
				String descriptn="Amortization Charge for Production ID ";													
				mJournal.setDescription(DateTrx+"/"+descriptn);
		      	boolean isSavemJournal=mJournal.save();
				if(!isSavemJournal)
				{
					System.out.println("Journal not saved");
					//commitok=false;
				}
				else
				{
					GL_Journal_ID=mJournal.get_ID();
					GL_JournalBatchDocNo=mJournal.getDocumentNo();
					global_Info=global_Info+"<br> Journal Document No : "+GL_JournalBatchDocNo;
				}
			}
			if(GL_Journal_ID!=0){												
				
				// Journal Line entry for debit account
					{	
						MAccount mAccount=null;
						mAccount=new MAccount(Env.getCtx(), 0, get_TrxName());
						int setAccount_ID= 1000340; //Amortization Expense  //debit 69025
						mAccount.setAccount_ID(setAccount_ID);;
						mAccount.setAD_Org_ID(m_AD_Org_ID);
						mAccount.setC_AcctSchema_ID(1000000);
						
						Boolean mAccountSave=mAccount.save();
						
						if(!mAccountSave)
						{
							System.out.println("Combination not saved");
							//commitok=false;
						}
						else
						{
							combination_ID=mAccount.get_ID();
							//GL_JournalBatchDocNo=mJournal.getDocumentNo();
							//global_Info=" Journal Document No : "+GL_JournalBatchDocNo;							
						}
				 if(combination_ID!=0){
					 
					 	mJournalLine=new MJournalLine(mJournal);
						mJournalLine.setGL_Journal_ID(GL_Journal_ID);
						mJournalLine.setC_Currency_ID(322);
						mJournalLine.setC_ConversionType_ID(114);
						//mJournalLine.setLine((i+1)*10);
						mJournalLine.setLine(10);
						mJournalLine.setAD_Org_ID(m_AD_Org_ID);
						mJournalLine.setC_ValidCombination_ID(combination_ID);
						mJournalLine.setDescription("Amortization Charge for Production ID ");
						BigDecimal qty= Env.ZERO; //birdQty;
						BigDecimal totamount=Env.ZERO; //amt;
						mJournalLine.setQty(qty);															
						mJournalLine.setAmtSourceDr(totamount.negate()); // accountType starts with E
						mJournalLine.setAmtAcctDr(totamount.negate());  // accountType starts with E
																																			
						boolean isSavemJournalline=mJournalLine.save();
						if(!isSavemJournalline)
						{
							System.out.println("Journal line not saved");
							//commitok=false;
						}
						else
						{
							GL_Journalline_ID=mJournalLine.get_ID();
							GL_JournalBatchlineDocNo=mJournal.getDocumentNo();
						}
						
				 }
				 
				 
				 
			}
					
			//  Journal Line Entry for credit account
			{	
				
					MAccount mAccount=null;
					mAccount=new MAccount(Env.getCtx(), 0, get_TrxName());
					int setAccount_ID= 1000773; //Provision for Amortization   //credit 26120
					mAccount.setAccount_ID(setAccount_ID);;
					mAccount.setAD_Org_ID(m_AD_Org_ID);
					mAccount.setC_AcctSchema_ID(1000000);
					
					Boolean mAccountSave=mAccount.save();
					
					if(!mAccountSave)
					{
						System.out.println("Combination not saved");
						//commitok=false;
					}
					else
					{
						combination_ID=mAccount.get_ID();
						//GL_JournalBatchDocNo=mJournal.getDocumentNo();
						//global_Info=" Journal Document No : "+GL_JournalBatchDocNo;
						
					}
			 if(combination_ID!=0){
				 	mJournalLine=new MJournalLine(mJournal);
					mJournalLine.setGL_Journal_ID(GL_Journal_ID);
					mJournalLine.setC_Currency_ID(322);
					mJournalLine.setC_ConversionType_ID(114);
					mJournalLine.setLine(20);
					mJournalLine.setAD_Org_ID(m_AD_Org_ID);
					mJournalLine.setC_ValidCombination_ID(combination_ID);
					mJournalLine.setDescription("Amortization Charge for Production ID ");
					BigDecimal qty= Env.ZERO; //birdQty;
					BigDecimal totamount=Env.ZERO; //amt;
					mJournalLine.setQty(qty);															
					mJournalLine.setAmtSourceCr(totamount.negate());
					mJournalLine.setAmtAcctCr(totamount.negate()); 

					boolean isSavemJournalline=mJournalLine.save();
					if(!isSavemJournalline)
					{
						System.out.println("Journal line not saved");
						//commitok=false;
					}
					else
					{
						GL_Journalline_ID=mJournalLine.get_ID();
						GL_JournalBatchlineDocNo=mJournal.getDocumentNo();
					}
					
			 }
		}
			 
	}

  boolean isProcessed=mJournalBatch.processIt(MJournalBatch.DOCACTION_Complete);
  if(!isProcessed)
  {
	  info="Error :Journal Batch not completed";	
	  //commitok = false; 
  }
  else
  {
	    mJournalBatch.setDocStatus(mJournalBatch.DOCSTATUS_Completed);
		mJournalBatch.setDocAction(mJournalBatch.DOCACTION_Close);
		mJournalBatch.setProcessed(true);
		boolean isSaveSO=mJournalBatch.save();
		if(!isSaveSO)
		{
			info="Error :Journal Batch not saved";	
			//commitok = false; 
		}
	 System.out.println("================ Journal Batch is completed =============");
  }						

	}
catch (Exception e1) 
{
	e1.printStackTrace();
	
}

	    	
	}*/
	

	public void getAttributeSetInstanceID()
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" select min(m_production.movementdate),m_attributesetinstance.m_attributesetinstance_id"+
				" from "+
				" m_productionplan "+
				" join m_productionline on "+
				" m_productionline.m_productionplan_id=m_productionplan.m_productionplan_id and m_productionline.movementqty > 0 "+
				" join m_production on m_productionplan.m_production_id=m_production.m_production_id "+
				" join m_product on m_productionline.m_product_id=m_product.m_product_id "+
				" join m_attributesetinstance on m_productionline.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id "+
				" where "+
				"     m_productionplan.ad_org_id= "+m_AD_Org_ID +
				"     and m_productionplan.m_product_id in(select m_product_id from m_product where m_attributeset_id = 1000002) "+
				"     and m_productionplan.m_locator_id="+m_M_Locator_ID+
				"     and split_part( m_attributesetinstance.description,'_',1)= '"+m_Flock+"'"+
				"     and cast(substring( m_product.value from 3 for 1)as int)%2 != 0"+
				" group by m_attributesetinstance.m_attributesetinstance_id "
				);

		log.fine("InvSQL=" + sql.toString());
		System.out.println("SQl :::  "+sql);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					
					attributesetInstance_ID=rs.getInt(2);
					minDate=rs.getTimestamp(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	public BigDecimal getAmtacctcrFact()
	{
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		BigDecimal acctcrAmt=Env.ZERO;
		
		sql.append(" Select SUM(amtacctcr) "+
				   " from Fact_Acct "+
				   " where AD_Table_ID=325 "+
				   " AND dateacct between '"+minDate+"' and '"+m_GivenDateValue+"'"+
		           " AND AD_Org_ID="+ m_AD_Org_ID+" AND M_Locator_ID="+m_M_Locator_ID+" AND M_Product_ID=1016194 AND Qty<0"+
		           " AND  split_part(description, 'AmortizationCharge For ||', 2)='"+attributesetInstance_ID+")' "
		           );
		log.fine("InvSQL=" + sql.toString());
		System.out.println("SQl :::  "+sql);

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					acctcrAmt=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return acctcrAmt;
	}
	
	/*public Timestamp getMinDate()
	{
		StringBuffer sql = new StringBuffer("");
		//int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp minimumDate=null;
		sql = new StringBuffer("");
		sql.append( " select min(m_production.movementdate) "+
					" from  m_production "+
					" join m_productionplan on m_productionplan.m_production_id=m_production.m_production_id "+
					" join m_productionline on m_productionline.m_productionplan_id=m_productionplan.m_productionplan_id "+
					" join m_product on (m_productionplan.m_product_id=m_product.m_product_id ) "+
					" join m_product mp on m_productionline.m_product_id=mp.m_product_id "+
					" where m_production.ad_org_id="+m_AD_Org_ID+" and m_productionline.m_locator_id="+m_M_Locator_ID+" and m_product.value  like '%333' and "+
					" mp.value  like '%999'  and m_productionline.m_attributesetinstance_id="+attributesetInstance_ID+" and m_productionline.movementqty < 0 "
				);

		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					minimumDate=rs.getTimestamp(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return minimumDate;
	}*/
	
	public BigDecimal getacctDrAmt(Timestamp minCDate)
	{
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		BigDecimal acctDrAmt=Env.ZERO;
		sql.append( " select sum(amtacctcr) "+
					" from "+
		            " m_inout "+
		            " join m_inoutline on (m_inout.m_inout_id=m_inoutline.m_inout_id) "+
		            " join fact_acct on (fact_acct.ad_table_id=319 and "+
		            " fact_acct.record_id = m_inout.m_inout_id and fact_acct.line_id = m_inoutline.m_inoutline_id) "+
		            " where "+
		           " m_inout.movementdate between '"+minCDate+"' and ' "+m_GivenDateValue +"'"+
		           " and m_inout.ad_org_id="+m_AD_Org_ID+
		           " and m_inoutline.m_product_id in(select m_product_id from m_product where value like '___333') "+
		           " and m_inoutline.m_locator_id="+m_M_Locator_ID 
				);
		System.out.println("SQl :::  "+sql);
		log.fine("InvSQL=" + sql.toString());

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				acctDrAmt=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return acctDrAmt;
	}

}	//	AmortizationAdjustment