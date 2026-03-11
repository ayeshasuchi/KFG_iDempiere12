package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_InOut;
import org.compiere.acct.Doc_Invoice;
import org.compiere.acct.Doc_Order;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBankStatement;
import org.compiere.model.MBankStatementLine;
import org.compiere.model.MCost;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMatchInv;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.X_C_Invoice;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_I_BankStatement;
import org.compiere.model.X_M_InOut;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;

/**
 *	Process Match Bank Statement
 *	
 *  @author Muntasim@Sysnova
 *  @date 29 Mar 11
 *  @version 1.0
 *  @Updated 29 Mar 11
 */
              
public class MatchBankSt extends SvrProcess       
{
	private Timestamp	DateFrom = null;
	private Timestamp	DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	
	Properties ctx = Env.getCtx();
	int AD_Client_ID=0;
	int m_AD_Org_ID = 0;
    String m_DateFrom = "";
    String m_DateTo = "";
	/**
	 *  Prepare - get Parameters.
	 */
	protected void prepare()
	{  
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("DateFrom"))
				DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("DateTo"))
				DateTo = (Timestamp)para[i].getParameter();
		}
	  //  prepare
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		m_DateFrom = DB.TO_DATE(DateFrom);
		m_DateTo = DB.TO_DATE(DateTo);
	}
	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		String msg = "";
		ArrayList data=get_I_BankStatements();
		
		
		int i_bankstatement_id=0,c_bankaccount_id=0;
		String bank_slip_no="";
		BigDecimal stmtamt=Env.ZERO;
		HashMap bankSt_hm=new HashMap();
		//System.out.println("data::"+data);
		for (int i = 0; i < data.size(); i++)
		{
			Vector v=(Vector)data.get(i);
			i_bankstatement_id = ((Integer)v.get(0));
			c_bankaccount_id = ((Integer)v.get(1));
			bank_slip_no=((String)v.get(2));
			stmtamt=((BigDecimal)v.get(3));
			
			ArrayList pmtList=null;
			if(c_bankaccount_id>0)
			{	
				pmtList=isMatch(c_bankaccount_id,bank_slip_no,stmtamt);
			}
			//System.out.println("pmtList::"+pmtList);
			if(pmtList !=null && pmtList.size()>0)
			{	
				MBankStatement statement=null;
				X_I_BankStatement imp= new X_I_BankStatement(ctx, i_bankstatement_id, get_TrxName());
				//System.out.println("bankSt_hm::"+bankSt_hm);
				if(bankSt_hm.containsKey(""+c_bankaccount_id))
				{
					statement=(MBankStatement)bankSt_hm.get(""+c_bankaccount_id);
				}
				else
				{
					statement=insertBankStatement(i_bankstatement_id,imp);
					addLog(statement.getName());
					bankSt_hm.put(""+c_bankaccount_id, statement);
				}
				if(statement!=null)
				{
					int insert=0;
					MBankStatementLine mBankStatementLine=null;
					for (int j = 0; j < pmtList.size(); j++)
					{
						Vector v1=(Vector)pmtList.get(j);
						int c_payment_id = ((Integer)v1.get(0));
						mBankStatementLine=insertBankStatementLine(statement,imp,c_payment_id); 
						if(mBankStatementLine!=null)
						{
							insert++;
						}
					}//for pmtList.size()
					if(insert>0)
					{	
						imp.setC_BankStatement_ID(statement.getC_BankStatement_ID());
						imp.setI_IsImported(true);
						if(insert==1)
							imp.setC_BankStatementLine_ID(mBankStatementLine.getC_BankStatementLine_ID());
						imp.save();
					}
				}//if(statement!=null)
			}//if(pmtList !=null && pmtList.size()>0)
		} //for data.size()
		msg="Total Bank Statement Created: "+bankSt_hm.size();
		return msg;		
	}
	
	public ArrayList get_I_BankStatements()
	{
		ArrayList data=new ArrayList();
		String sql="";
		sql = 
	    	  " SELECT " +
	    	  " i_bankstatement_id,c_bankaccount_id,linedescription,stmtamt "+
	    	  " FROM"+
	    	  " I_BankStatement"+
	    	  " WHERE"+ 
	    	  " i_isimported='N'" +
	    	  " AND statementdate between "+m_DateFrom+" "+"AND "+ m_DateTo+" "+ "" +
	    	  //" AND AD_Client_ID=100000"+
	    	  "";
		//System.out.println("sql::"+sql);
	     try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getString(3));
					line.add(rs.getBigDecimal(4));
					data.add(line);
				}
			rs.close();
			pstmt.close();
		 }
		 catch (SQLException e)
		 {
			 System.out.println(e.getMessage());
		 }
		return data;
	}
	
   private ArrayList isMatch(int c_bankaccount_id,String bank_slip_no,BigDecimal amt)
   {
	    ArrayList pmtList=new ArrayList();
		String sql = " select " +
					 " C_Payment_ID,payamt" +
					 " From C_Payment " +
				     " where " +
				     " a_name='"+bank_slip_no+"' " +
					 " AND c_bankaccount_id="+c_bankaccount_id+"" +
					 " AND posted='Y'" +
					 " AND isreconciled='N'" 
					 ;
		//System.out.println("sql::"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal total_amt=Env.ZERO;
			while(rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				pmtList.add(line);
				BigDecimal payamt=rs.getBigDecimal(2);
				if(payamt !=null)
					total_amt=total_amt.add(payamt);
			}
			rs.close();
			pstmt.close();
			//System.out.println("total_amt::"+total_amt+"amt::"+amt);
			 if(total_amt.compareTo(amt)==0)//payamt exact match
			 {
				 
			 }
			 else
			 {
				 pmtList=null; 
			 }
		 }catch (SQLException e)
		 {
			 System.out.println(e.getMessage());
		 }
		 return pmtList;
   }
   
   
   private MBankStatement insertBankStatement(int i_bankstatement_id,X_I_BankStatement imp)
   {
	   	MBankStatement statement = null;
	   	MBankAccount account=null;
		//	Get the bank account for the first statement
		if (account == null)
		{
			account = MBankAccount.get (ctx, imp.getC_BankAccount_ID());
		}
		//	New Statement
		if (statement == null)
		{
			statement = new MBankStatement(account);
			statement.setEndingBalance(Env.ZERO);
			//	Copy statement data
			if (imp.getName() != null)
			{
				statement.setName(imp.getName());
			}
			if (imp.getStatementDate() != null)
			{
				statement.setStatementDate(imp.getStatementDate());
			}
			String desc="";
			if(imp.getDescription()==null || imp.getDescription().equals(""))
				desc="";
			Timestamp now = new Timestamp(System.currentTimeMillis());
			statement.setDescription("MatchProcess -"+now+""+desc);
			statement.setEftStatementReference(imp.getEftStatementReference());
			statement.setEftStatementDate(imp.getEftStatementDate());
			if (!statement.save())
			{
				statement=null;
			}
			else
			{
				System.out.println(""+statement.getDescription());
			}
		}
	   	return statement;
   }
   
   private MBankStatementLine insertBankStatementLine(MBankStatement statement,X_I_BankStatement imp,int c_payment_id)
   {
	   	MBankStatementLine line=null;
		//	New StatementLine
	   	line = new MBankStatementLine(statement);
		
		//	Copy statement line data
		line.setReferenceNo(imp.getReferenceNo());
		line.setDescription(imp.getLineDescription());
		//line.setStatementLineDate(imp.getStatementLineDate());
		//line.setDateAcct(imp.getStatementLineDate());
		//line.setValutaDate(imp.getValutaDate());
		//line.setStatementLineDate(imp.getStatementDate());
		line.setDateAcct(imp.getStatementDate());
		line.setValutaDate(imp.getStatementDate());
		line.setIsReversal(imp.isReversal());
		line.setC_Currency_ID(imp.getC_Currency_ID());
		line.setTrxAmt(imp.getTrxAmt());
		//line.setStmtAmt(imp.getStmtAmt());
		if (imp.getC_Charge_ID() != 0)
		{
			line.setC_Charge_ID(imp.getC_Charge_ID());
		}
		line.setInterestAmt(imp.getInterestAmt());
		line.setChargeAmt(imp.getChargeAmt());
		line.setMemo(imp.getMemo());
		if (c_payment_id != 0)
		{
			MPayment payment= new MPayment(ctx, c_payment_id, get_TrxName());
			line.setPayment(payment);
			line.setStatementLineDate(payment.getDateAcct());
		}
		//	Save statement line
		if (!line.save())
		{
			line=null;
		}
		return line;
   }
}	
	
