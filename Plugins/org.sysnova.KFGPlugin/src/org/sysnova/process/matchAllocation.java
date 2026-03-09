package org.compiere.process;
/*
 *  Match Allocation class will be called by fact at the time of inter or intra company decision making
* The amount of code per non-native, non-abstract method is limited to 65536 bytes by the sizes
 *	pick the data from allocation table
 *  Author Shyamal
 */
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
//import java.util.Properties;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map;
import java.util.Vector;
//import java.util.logging.Level;

//import org.compiere.model.I_C_DocType;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MPayment;
import org.compiere.util.DB;
import org.compiere.util.Env;
//import org.compiere.util.Trx;

public class matchAllocation{
	SortedMap invMap = new TreeMap();
	ArrayList pmtlist = new ArrayList();
	ArrayList pmtlist1 = new ArrayList();
	MAllocationLine allocationlineID=null;
	BigDecimal payment_restOfAmt=Env.ZERO;
	BigDecimal invoice_restOfAmt=Env.ZERO;
	int m_allocationline=0;
	int m_allocationline1=0;
	PreparedStatement pstmt = null;
	ResultSet rs = null;
	String sql=null;
	PreparedStatement pstmt1 = null;
	ResultSet rs1 = null;
	String sql1=null;
	int paymentID=0;
	int paymentID1=0;
	int invoiceID=0;
	int invoiceID1=0;
	
	//////////
	int c_allocationLine_ID=0;
	int TargetDocType=0;
	MInvoice mi=null;
	MPayment mp=null;
	 MCashLine cl=null;
	String dtname1=null;
	String dtname2=null;
	ArrayList PayIdList=new ArrayList();
	ArrayList InvIdList=new ArrayList();
	Object[] 		mPayments = null;
	Object[] 		mInvoices = null;
	ArrayList<Object> paymentlist = new ArrayList<Object>();
	ArrayList<Object> invoicelist = new ArrayList<Object>();
	MDocType dt=null;
	BigDecimal pmt_allocatedAmt=Env.ZERO;
	Object l=new ArrayList<Object>();
	int p=0;
	Exception e=null;
	public Map matchPayment(int m_allocation_id) throws Exception
	{
		inter(m_allocation_id);
		
		mPayments = new Object[paymentlist.size ()];
		paymentlist.toArray (mPayments);
		mInvoices = new Object[invoicelist.size ()];
		invoicelist.toArray (mInvoices);
		int count = 0;
		for ( p = 0; p < mPayments.length; p++)
		{
			if(mPayments[p]==null) continue; if(mPaymentsCnt>2) break;
				///Object l=new ArrayList<Object>();
				l=mPayments[p];
				//Exception e=null;
			try{
			if((MPayment)l instanceof MPayment)
				{
				MPayment payment =(MPayment) mPayments[p];
				paymentID=payment.getC_Payment_ID();
				paymentID1=paymentID;
				sql="select c_allocationline_id from c_allocationline where c_payment_id="+payment.getC_Payment_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
				c_allocationLine_ID=DB.getSQLValue(get_TrxName(), sql);
				checkNotExistPaymentAllocationID();
				if(payment !=null)
				{
					if(!payment.getDocStatus().equals(MPayment.DOCSTATUS_Completed)){
						if(!payment.getDocStatus().equals(MPayment.DOCSTATUS_Closed))
							continue;
					}
					if(payment_restOfAmt.compareTo(Env.ZERO)==0)
					{
						pmt_allocatedAmt = payment.getAllocatedAmtForIntraInter(m_allocation_id);
					}
					else
					{
						pmt_allocatedAmt=payment_restOfAmt;
					}
					 
					for (int i = 0; i < mInvoices.length; i++)
					{
						if(mInvoices[i]==null) continue; if(mInvoicesCnt>2) break;
						 l=new ArrayList<Object>();
							l=mInvoices[i];
							e=null;
							try{
								if((MInvoice)l instanceof MInvoice)
									{
									MInvoice invoice =(MInvoice) mInvoices[i];
									invoiceID=invoice.getC_Invoice_ID();
									invoiceID1=invoiceID;
									sql1="select c_allocationline_id from c_allocationline where c_invoice_id="+invoice.getC_Invoice_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id";
									int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
									if(invoice !=null)
									{
										if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Completed))
										{
											if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Closed))
												continue;
										}
										int C_Invoice_ID=invoice.getC_Invoice_ID();
										checkNotExistInvoiceAllocationID();
										if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
										{
											allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());
										}
										else
										{
											allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline, get_TrxName());
										}
										if(!AutoManual()==true) continue;
										BigDecimal inv_allocatedAmt=Env.ZERO;
										if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
										{
											inv_allocatedAmt=invoice.getAllocatedAmtForIntraInter(m_allocation_id);
										}
										else
										{
											inv_allocatedAmt=invoice_restOfAmt;
										}
										BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
										if(difference.signum()>0)
										{
											mInvoices[i] = null;
											payment_restOfAmt=difference;
											pmt_allocatedAmt=payment_restOfAmt;
											invoice_restOfAmt=Env.ZERO;
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(inv_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
											}
											else
											{
											pmtlist.add(v);
											pmtlist1.add(v);
											}
										}
										else if(difference.signum()==0)
										{
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(pmt_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else
											{
											pmtlist.add(v);
											pmtlist1.add(v);
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
											mInvoices[i] = null;
											mPayments[p] = null;
											invoice = null;
											payment_restOfAmt=Env.ZERO;
											invoice_restOfAmt=Env.ZERO;
											break;
										}
										else if(difference.signum()<0)
										{
											invoice_restOfAmt=difference.abs();
											payment_restOfAmt=Env.ZERO;
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(pmt_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else{
											pmtlist.add(v);
											pmtlist1.add(v);
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
											mPayments[p] = null;
											invoice = null;
											break;
										}
										if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
										{
											invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
										}
										else{
										invMap.put(""+m_allocationline, pmtlist);
										invMap.put(""+m_allocationline1, pmtlist1);
										}
									}
									else
									{}
								  }
								}
							catch (Exception e1) {
								e=e1;
								}
							finally	{
								if(e!=null){
									MPayment invoice =(MPayment)mInvoices[i];
									paymentID=invoice.getC_Payment_ID();
									sql1="select c_allocationline_id from c_allocationline where c_payment_id="+invoice.getC_Payment_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
									int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
									if(invoice !=null){
										if(!invoice.getDocStatus().equals(MPayment.DOCSTATUS_Completed))
										{
											if(!invoice.getDocStatus().equals(MPayment.DOCSTATUS_Closed))
												continue;
										}
										int C_Payment_ID=invoice.getC_Payment_ID();
										checkNotExistInvoiceAllocationID();
										if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
										{
											allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());
										}
										else{
											allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline, get_TrxName());
										}
										if(!AutoManual()==true) continue;
										BigDecimal inv_allocatedAmt=Env.ZERO;
										if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
										{
											inv_allocatedAmt=invoice.getAllocatedAmtForIntraInter(m_allocation_id);
										}
										else{
											inv_allocatedAmt=invoice_restOfAmt;
										}
										BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
										if(difference.signum()>0)
										{
											mInvoices[i] = null;
											payment_restOfAmt=difference;
											pmt_allocatedAmt=payment_restOfAmt;
											invoice_restOfAmt=Env.ZERO;
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(inv_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
											}
											else{
											pmtlist.add(v);
											pmtlist1.add(v);
											}
											e=null;
										}
										else if(difference.signum()==0)
										{
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(pmt_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else{
											pmtlist.add(v);
											pmtlist1.add(v);
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
											mInvoices[i] = null;
											mPayments[p] = null;
											payment = null;
											e=null;
											payment_restOfAmt=Env.ZERO;
											invoice_restOfAmt=Env.ZERO;
											break;
										}
										else if(difference.signum()<0)
										{
											invoice_restOfAmt=difference.abs();
											payment_restOfAmt=Env.ZERO;
											Vector v=new Vector();
											v.add(""+payment.getAD_Org_ID());
											v.add(""+invoice.getAD_Org_ID());
											v.add(payment.getDateTrx());
											v.add(pmt_allocatedAmt.abs());
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												pmtlist.add(v);
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else{
											pmtlist.add(v);
											pmtlist1.add(v);
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
											mPayments[p] = null;
											payment = null;
											e=null;
											break;
										}
										if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
										{
											invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
										}
										else
										{
										invMap.put(""+m_allocationline, pmtlist);
										invMap.put(""+m_allocationline1, pmtlist1);
										}
									}
									else
									{}
									}
								}
							if(i+1==mInvoices.length) {i=-1; mInvoicesCnt++;}
					    }
					}
			  }
			}
			catch (Exception e2) {
				e=e2;
				}
		finally	{
				try{
					if(e!=null){
						
						if((MInvoice)l instanceof MInvoice) {
						MInvoice payment =(MInvoice) mPayments[p];
						invoiceID=payment.getC_Invoice_ID();
						sql="select c_allocationline_id from c_allocationline where c_invoice_id="+payment.getC_Invoice_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
						c_allocationLine_ID=DB.getSQLValue(get_TrxName(), sql);
						checkNotExistPaymentAllocationID();	
						if(payment !=null)
						{
							if(!payment.getDocStatus().equals(MPayment.DOCSTATUS_Completed))
							{
								if(!payment.getDocStatus().equals(MPayment.DOCSTATUS_Closed))
									continue;
							}
							if(payment_restOfAmt.compareTo(Env.ZERO)==0)
							{
								pmt_allocatedAmt = payment.getAllocatedAmtForIntraInter(m_allocation_id);
							}
							else{
								pmt_allocatedAmt=payment_restOfAmt;
							}
						
							for (int i = 0; i < mInvoices.length; i++)
							{
								if(mInvoices[i]==null) continue; if(mInvoicesCnt>2) break;
								l=new ArrayList<Object>();
								l=mInvoices[i];
								e=null;
								try{
									if((MInvoice)l instanceof MInvoice)
										{
										MInvoice invoice =(MInvoice) mInvoices[i];
										invoiceID=invoice.getC_Invoice_ID();
										sql1="select c_allocationline_id from c_allocationline where c_invoice_id="+invoice.getC_Invoice_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
										int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
									
										if(invoice !=null)
										{
											if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Completed)) 
											{
												if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Closed))
													continue;
											}
											int C_Invoice_ID=invoice.getC_Invoice_ID();
											checkNotExistInvoiceAllocationID();
											if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
											{
												allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());
											}
											else
											{
												allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline, get_TrxName());
											}
											if(!AutoManual()==true) continue;
											BigDecimal inv_allocatedAmt=Env.ZERO;
											if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
											{
												inv_allocatedAmt=invoice.getAllocatedAmtForIntraInter(m_allocation_id);
											}
											else{
												inv_allocatedAmt=invoice_restOfAmt;
											}
											BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
											if(difference.signum()>0)
											{
												mInvoices[i] = null;
												payment_restOfAmt=difference;
												pmt_allocatedAmt=payment_restOfAmt;
												invoice_restOfAmt=Env.ZERO;
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(payment.getDateInvoiced());
												v.add(inv_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												}
											}
											else if(difference.signum()==0)
											{
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(payment.getDateInvoiced());
												v.add(pmt_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
													invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												invMap.put(""+m_allocationline, pmtlist);
												invMap.put(""+m_allocationline1, pmtlist1);
												}
												mInvoices[i] = null;
												mPayments[p] = null;
												invoice = null;
												payment_restOfAmt=Env.ZERO;
												invoice_restOfAmt=Env.ZERO;
												break;
											}
											else if(difference.signum()<0)
											{
												invoice_restOfAmt=difference.abs();
												payment_restOfAmt=Env.ZERO;
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(payment.getDateInvoiced());
												v.add(pmt_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
													invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												invMap.put(""+m_allocationline, pmtlist);
												invMap.put(""+m_allocationline1, pmtlist1);
												}
												mPayments[p] = null;
												invoice = null;
												break;
											}
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else{
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
										}
										else
										{}
										}
									}
								catch (Exception e21) {
									e=e21;
									}
								finally	{
									if(e!=null){
										MPayment invoice =(MPayment)mInvoices[i];
										paymentID=invoice.getC_Payment_ID();
										sql1="select c_allocationline_id from c_allocationline where c_payment_id="+invoice.getC_Payment_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
										int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
										if(invoice !=null)
										{
											if(!invoice.getDocStatus().equals(MPayment.DOCSTATUS_Completed))
											{
												if(!invoice.getDocStatus().equals(MPayment.DOCSTATUS_Closed))
													continue;
											}
											int C_Invoice_ID=payment.getC_Invoice_ID();
											checkNotExistInvoiceAllocationID();
											if(invoice_restOfAmt.compareTo(Env.ZERO)!=0)
											{
												allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());
											}
											else{
												allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline, get_TrxName());
											}
											if(!AutoManual()==true) continue;
											BigDecimal inv_allocatedAmt=Env.ZERO;
											if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
											{
												inv_allocatedAmt=invoice.getAllocatedAmtForIntraInter(m_allocation_id);
											}
											else{
												inv_allocatedAmt=invoice_restOfAmt;
											}
											BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
											if(difference.signum()>0)
											{
												mInvoices[i] = null;
												payment_restOfAmt=difference;
												pmt_allocatedAmt=payment_restOfAmt;
												invoice_restOfAmt=Env.ZERO;
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(invoice.getDateTrx());
												v.add(inv_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												}
												e=null;
											}
											else if(difference.signum()==0)
											{
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(invoice.getDateTrx());
												v.add(inv_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
													invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												invMap.put(""+m_allocationline, pmtlist);
												invMap.put(""+m_allocationline1, pmtlist1);
												}
												mInvoices[i] = null;
												mPayments[p] = null;
												payment = null;
												e=null;
												payment_restOfAmt=Env.ZERO;
												invoice_restOfAmt=Env.ZERO;
												break;
											}
											else if(difference.signum()<0)
											{
												Vector v=new Vector();
												v.add(""+payment.getAD_Org_ID());
												v.add(""+invoice.getAD_Org_ID());
												v.add(invoice.getDateTrx());
												v.add(pmt_allocatedAmt.abs());
												if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
												{
													pmtlist.add(v);
													invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
												}
												else{
												pmtlist.add(v);
												pmtlist1.add(v);
												invMap.put(""+m_allocationline, pmtlist);
												invMap.put(""+m_allocationline1, pmtlist1);
												}
												mPayments[p] = null;
												payment = null;
												e=null;
												invoice_restOfAmt=difference.abs();
												payment_restOfAmt=Env.ZERO;
												break;
											}
											if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
											{
												invMap.put(""+allocationlineID.getC_AllocationLine_ID(), pmtlist);
											}
											else
											{
											invMap.put(""+m_allocationline, pmtlist);
											invMap.put(""+m_allocationline1, pmtlist1);
											}
										}
										else
										{}
										}
									}
								if(i+1==mInvoices.length) {i=-1; mInvoicesCnt++;}
							}
						}
						}
						}
					}
			catch (Exception e3) {
					e=e3;
					}
			finally{
					if(e!=null){

								MCashLine payment =(MCashLine)mPayments[p];
								sql="select c_allocationline_id from c_allocationline where c_cashline_id="+payment.getC_CashLine_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id ";
								c_allocationLine_ID=DB.getSQLValue(get_TrxName(), sql);
								if(payment !=null)
								{
									cashData(payment,m_allocation_id);
								/*	MCash payment1 =new MCash(Env.getCtx(), payment.getC_Cash_ID(), get_TrxName());
									if(payment_restOfAmt.compareTo(Env.ZERO)==0)
									{
										pmt_allocatedAmt = payment.getAmount().add(payment.getDiscountAmt()).add(payment.getWriteOffAmt());
									}
									else{
										pmt_allocatedAmt=payment_restOfAmt;
									}
									for (int i = 0; i < mInvoices.length; i++)
									{
										 l=new ArrayList<Object>();
											l=mInvoices[i];
											e=null;
											try{
												if((MInvoice)l instanceof MInvoice)
													{
													MInvoice invoice =(MInvoice) mInvoices[i];
													//String 
													sql1="select c_allocationline_id from c_allocationline where c_invoice_id="+invoice.getC_Invoice_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id";
													int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
													if(invoice !=null)
													{
														if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Completed))
															continue;
														int C_Invoice_ID=invoice.getC_Invoice_ID();
														if(invMap.containsKey(""+c_allocationLine_ID))
														{
															pmtlist=(ArrayList)invMap.get(""+c_allocationLine_ID);
														}
														else{
															pmtlist=new ArrayList();
														}
														
														if(invMap.containsKey(""+c_allocationLine_ID1))
														{
															pmtlist1=(ArrayList)invMap.get(""+c_allocationLine_ID1);
														}
														else{
															pmtlist1=new ArrayList();
														}
														BigDecimal inv_allocatedAmt=Env.ZERO;
														if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
														{
															inv_allocatedAmt=invoice.getAllocatedAmt();
														}
														else{
															inv_allocatedAmt=invoice_restOfAmt;
														}
														BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
														 if(difference.signum()==0)
														{
															Vector v=new Vector(); v.add(""+payment.getAD_Org_ID());
															v.add(""+invoice.getAD_Org_ID()); v.add(payment1.getDateAcct());
															v.add(pmt_allocatedAmt.abs()); pmtlist.add(v);	pmtlist1.add(v);
															invMap.put(""+c_allocationLine_ID, pmtlist);
															invMap.put(""+c_allocationLine_ID1, pmtlist1);
															mInvoices[i] = null;mPayments[p] = null;invoice = null;	e=null;
															payment_restOfAmt=Env.ZERO;	invoice_restOfAmt=Env.ZERO;
															break;
														}
													}
													else
													{}
												  }
												}
											catch (Exception e31) {
												e=e31;
												}
											finally	{
												}
									    }*/
							}
						}
					}
				}
		if(p+1==mPayments.length) {p=-1; mPaymentsCnt++;}
		   }
		return invMap;
	}
private static	BigDecimal remainAmt=Env.ZERO;
	int cnt=0;
	int mPaymentsCnt=0;
	int mInvoicesCnt=0;
	boolean isManual=false;
private boolean AutoManual() throws Exception {
	
	boolean AM=true;
	if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0)
	{
		isManual=false;
		if(allocationlineID.getC_Invoice_ID()==invoiceID && allocationlineID.getC_Payment_ID()==paymentID)
		{
			
			if(invMap.containsKey(""+allocationlineID.getC_AllocationLine_ID()))
			{
				pmtlist=(ArrayList)invMap.get(""+allocationlineID.getC_AllocationLine_ID());
				//invoice_restOfAmt=remainInvAmt;
				return AM;
			}
			else
			{
				pmtlist=new ArrayList();
				//remainInvAmt=invoice_restOfAmt;
				return AM;
			}
		}
		else AM=false; if(paymentID!=paymentID1 && cnt==0) {paymentID=paymentID1;invoice_restOfAmt=Env.ZERO; cnt++;} else {paymentID=paymentID1;}
	}
// This else will check Auto allocation and create pmtlist & pmtlist1						
	else
	{
		isManual=true;
		try 
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				m_allocationline=rs.getInt(1);
				if(invMap.containsKey(""+m_allocationline)) continue;
				else break;
			}
 		}
		catch (Exception exception)
		{}
		finally
		{
			if(pstmt!=null) pstmt.close();pstmt=null;
			if(rs!=null) rs.close();rs=null;
		}
		if(invMap.containsKey(""+m_allocationline))
		{
			pmtlist=(ArrayList)invMap.get(""+m_allocationline);
		}
		else
		{
			pmtlist=new ArrayList();
		}
		checkNotExistInvoiceAllocationID();         //25-02-13 added
		allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());	//25-02-13 added
		if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0 && isManual==true) return false;	
		if(invMap.containsKey(""+m_allocationline1))
		{
			pmtlist1=(ArrayList)invMap.get(""+m_allocationline1);
		}
		else
		{
			pmtlist1=new ArrayList();
		}
		return AM;
	}
	return AM;
}

private void checkNotExistPaymentAllocationID() throws Exception {
	try 
	{
		pstmt = DB.prepareStatement (sql, get_TrxName());
		rs = pstmt.executeQuery ();
		while (rs.next ())
		{
			m_allocationline=rs.getInt(1);
			if(invMap.containsKey(""+m_allocationline)) continue;
			else break;
		}
		}
	catch (Exception exception)
	{}
	finally
	{
		if(pstmt!=null) pstmt.close();pstmt=null;
		if(rs!=null) rs.close();rs=null;
	}
}

private void checkNotExistInvoiceAllocationID() throws Exception {
	try 
	{
		pstmt1 = DB.prepareStatement (sql1, get_TrxName());
		rs1 = pstmt1.executeQuery ();
		while (rs1.next ())
		{
			
			m_allocationline1=rs1.getInt(1);
			allocationlineID=new MAllocationLine(Env.getCtx(), m_allocationline1, get_TrxName());	//25-02-13 added
			if(invMap.containsKey(""+m_allocationline1)) continue;
			if(allocationlineID.getC_Invoice_ID()!=0 && allocationlineID.getC_Payment_ID()!=0 && isManual==true) continue;	//25-02-13 added
			else break;
		}
		
		}
	catch (Exception exception)
	{
	}
	finally
	{
		if(pstmt1!=null) pstmt1.close(); pstmt1=null;
		if(rs1!=null) rs1.close(); rs1=null;
	}
}
/**
 * 	Set Trx
 *	@param trxName transaction
 */
private String m_trxName = null;
public void set_TrxName (String trxName)
{
	m_trxName = trxName;
}	//	setTrx

/**
 * 	Get Trx
 *	@return transaction
 */
public String get_TrxName()

{
	return m_trxName;
}	

private void inter(int m_allocation_id){
	MAllocationHdr m_allocation=new MAllocationHdr(Env.getCtx(),m_allocation_id,get_TrxName());
	MAllocationLine[] m_lines=m_allocation.getLines(true);
	for (int i = 0; i < m_lines.length; i++)
	{
		MAllocationLine mAllocationLine = m_lines[i];
		int C_Payment_ID=mAllocationLine.getC_Payment_ID();
		mp=new MPayment (Env.getCtx(), C_Payment_ID, get_TrxName());
		int C_invoice_ID=mAllocationLine.getC_Invoice_ID();
		mi=new MInvoice (Env.getCtx(), C_invoice_ID, get_TrxName());
		mi.getC_DocType_ID();
		int C_CashLine_ID=mAllocationLine.getC_CashLine_ID();
		cl=new MCashLine (Env.getCtx(), C_CashLine_ID, get_TrxName());
		Object payment=null;
		Object invoice=null;
		if(i==0)
		{
			if(C_Payment_ID!=0 && (!PayIdList.contains(C_Payment_ID)) && mp.getPayAmt().compareTo(Env.ZERO)==1)
			{
				TargetDocType = mp.getC_DocType_ID();
				dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
				String dtname=dt.getName();
				String[] dtnamestr=dtname.split(" ");
				dtname1=dtnamestr[0];
				dtname2=dtnamestr[1];
				payment = new MPayment (Env.getCtx(), C_Payment_ID, get_TrxName());
				paymentlist.add (payment);
				PayIdList.add(C_Payment_ID);
				if(C_invoice_ID!=0 && (!InvIdList.contains(C_invoice_ID)))
				{
					TargetDocType = mi.getC_DocType_ID();
					dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
					String invdtname=dt.getName();
					String[] invdtnamestr=invdtname.split(" ");
					String invdtname1=invdtnamestr[0];
					String invdtname2=invdtnamestr[1];
					invoice = new MInvoice (Env.getCtx(), C_invoice_ID, get_TrxName());
					if((invdtname1.equals(dtname1) && invdtname2.endsWith("Invoice")) || (!invdtname1.equals(dtname1) && invdtname2.endsWith("Credit")))
					{
					invoicelist.add (invoice);
					}
					else
					{
						paymentlist.add (invoice);
					}
					InvIdList.add(C_invoice_ID);
				}
			}
			else if((C_invoice_ID!=0 && (!InvIdList.contains(C_invoice_ID))) || (C_Payment_ID !=0 && mp.getPayAmt().compareTo(Env.ZERO)==-1 && (!PayIdList.contains(C_Payment_ID))) || (C_CashLine_ID!=0) )
			{
				if(C_invoice_ID!=0)
				{
					TargetDocType = mi.getC_DocType_ID();
					dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
					String dtname=dt.getName();
					String[] dtnamestr=dtname.split(" ");
					dtname1=dtnamestr[0];
					dtname2=dtnamestr[1];
					invoice = new MInvoice (Env.getCtx(), C_invoice_ID, get_TrxName());
					if(dtname2.endsWith("Invoice"))
					{
						invoicelist.add (invoice);
					}
					else
					{
						paymentlist.add (invoice);
					}
					InvIdList.add(C_invoice_ID);
				}
				if(C_Payment_ID!=0 && mp.getPayAmt().compareTo(Env.ZERO)==-1 && (!PayIdList.contains(C_Payment_ID)))
				{
					TargetDocType = mp.getC_DocType_ID();
					dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
					String dtname=dt.getName();
					String[] dtnamestr=dtname.split(" ");
					dtname1=dtnamestr[0];
					dtname2=dtnamestr[1];
					payment = new MPayment (Env.getCtx(), C_Payment_ID, get_TrxName());
					invoicelist.add (payment);
					PayIdList.add(C_Payment_ID);
				}
				if((C_CashLine_ID !=0))
				{
					payment= new MCashLine (Env.getCtx(), C_CashLine_ID, get_TrxName());
					paymentlist.add (payment);
				}
			}
		}
		else
		{
			if(C_Payment_ID!=0 && (!PayIdList.contains(C_Payment_ID)) && mp.getPayAmt().compareTo(Env.ZERO)==1)
			{
				TargetDocType = mp.getC_DocType_ID();
				dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
				String paydtname=dt.getName();
				String[] paydtnamestr=paydtname.split(" ");
				String paydtname1=paydtnamestr[0];
				String paydtname2=paydtnamestr[1];
				payment = new MPayment (Env.getCtx(), C_Payment_ID, get_TrxName());
				if(paydtname1.equals(dtname1))
				{
				paymentlist.add (payment);
				}
				else
				{
					invoicelist.add (payment);
				}
				PayIdList.add(C_Payment_ID);
				if(C_invoice_ID!=0 && (!InvIdList.contains(C_invoice_ID)))
				{
					TargetDocType = mi.getC_DocType_ID();
					dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
					String invdtname=dt.getName();
					String[] invdtnamestr=invdtname.split(" ");
					String invdtname1=invdtnamestr[0];
					String invdtname2=invdtnamestr[1];
					invoice = new MInvoice (Env.getCtx(), C_invoice_ID, get_TrxName());
					if((invdtname1.equals(dtname1) && invdtname2.endsWith("Invoice")) || (!invdtname1.equals(dtname1) && invdtname2.endsWith("Credit")))
					{
						invoicelist.add (invoice);
					}
					else
					{
						paymentlist.add (invoice);
					}
					InvIdList.add(C_invoice_ID);
				}
			}
			else if(C_invoice_ID!=0 && (!InvIdList.contains(C_invoice_ID)) || (C_Payment_ID !=0 && mp.getPayAmt().compareTo(Env.ZERO)==-1 && (!PayIdList.contains(C_Payment_ID))))
			{
				if(C_invoice_ID!=0)
				{
				TargetDocType = mi.getC_DocType_ID();
				dt=new MDocType(Env.getCtx(), TargetDocType,get_TrxName());
				String invdtname=dt.getName();
				String[] invdtnamestr=invdtname.split(" ");
				String invdtname1=invdtnamestr[0];
				String invdtname2=invdtnamestr[1];
				invoice = new MInvoice (Env.getCtx(), C_invoice_ID, get_TrxName());
				if((invdtname1.equals(dtname1) && invdtname2.endsWith("Invoice")) || (!invdtname1.equals(dtname1) && invdtname2.endsWith("Credit")))
				{
				invoicelist.add (invoice);
				}
				else
				{
					paymentlist.add (invoice);
				}
				InvIdList.add(C_invoice_ID);
				}

				if(C_Payment_ID!=0 && mp.getPayAmt().compareTo(Env.ZERO)==-1 && (!PayIdList.contains(C_Payment_ID)))
				{
					payment = new MPayment (Env.getCtx(), C_Payment_ID, get_TrxName());
					invoicelist.add (payment);
					PayIdList.add(C_Payment_ID);
				}
			}
		}
	}
}

private void cashData(MCashLine payment,int m_allocation_id)
{
	MCash payment1 =new MCash(Env.getCtx(), payment.getC_Cash_ID(), get_TrxName());
	if(payment_restOfAmt.compareTo(Env.ZERO)==0)
	{
		pmt_allocatedAmt = payment.getAmount().add(payment.getDiscountAmt()).add(payment.getWriteOffAmt());
	}
	else{
		pmt_allocatedAmt=payment_restOfAmt;
	}
	for (int i = 0; i < mInvoices.length; i++)
	{
		 l=new ArrayList<Object>();
			l=mInvoices[i];
			e=null;
			try{
				if((MInvoice)l instanceof MInvoice)
					{
					MInvoice invoice =(MInvoice) mInvoices[i];
					//String 
					sql1="select c_allocationline_id from c_allocationline where c_invoice_id="+invoice.getC_Invoice_ID()+" and c_allocationhdr_id="+m_allocation_id+" order by c_allocationline_id";
					int c_allocationLine_ID1=DB.getSQLValue(get_TrxName(), sql1);
					if(invoice !=null)
					{
						if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Completed))
						{
							if(!invoice.getDocStatus().equals(MInvoice.DOCSTATUS_Closed))
								continue;
						}
						int C_Invoice_ID=invoice.getC_Invoice_ID();
						if(invMap.containsKey(""+c_allocationLine_ID))
						{
							pmtlist=(ArrayList)invMap.get(""+c_allocationLine_ID);
						}
						else{
							pmtlist=new ArrayList();
						}
						
						if(invMap.containsKey(""+c_allocationLine_ID1))
						{
							pmtlist1=(ArrayList)invMap.get(""+c_allocationLine_ID1);
						}
						else{
							pmtlist1=new ArrayList();
						}
						BigDecimal inv_allocatedAmt=Env.ZERO;
						if(invoice_restOfAmt.compareTo(Env.ZERO)==0)
						{
							inv_allocatedAmt=invoice.getAllocatedAmt();
						}
						else{
							inv_allocatedAmt=invoice_restOfAmt;
						}
						BigDecimal difference = pmt_allocatedAmt.abs().subtract(inv_allocatedAmt.abs());
						 if(difference.signum()==0)
						{
							Vector v=new Vector(); v.add(""+payment.getAD_Org_ID());
							v.add(""+invoice.getAD_Org_ID()); v.add(payment1.getDateAcct());
							v.add(pmt_allocatedAmt.abs()); pmtlist.add(v);	pmtlist1.add(v);
							invMap.put(""+c_allocationLine_ID, pmtlist);
							invMap.put(""+c_allocationLine_ID1, pmtlist1);
							mInvoices[i] = null;mPayments[p] = null;invoice = null;	
							e=null;
							payment_restOfAmt=Env.ZERO;	invoice_restOfAmt=Env.ZERO;
							break;
						}
					}
					else
					{}
				  }
				}
			catch (Exception e31) {
				e=e31;
				}
			finally	{
				}
	    }
}		
					

}