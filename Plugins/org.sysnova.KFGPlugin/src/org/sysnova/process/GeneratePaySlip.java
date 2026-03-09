package org.eevolution.process; 
//org.eevolution.process.GeneratePaySlip
 	
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level; 
 	
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_T_HR_PaySlip;

/**
 *	Generate Pay Slip using temporary table
 *	
 *  @author Nurul Asad @ Sysnova 
 */
 	
 	public class GeneratePaySlip extends SvrProcess 
 	{ 
 		public static final String PARAM_HR_Process_ID = "HR_Process_ID"; 
 	    public static final String PARAM_AD_Org_ID = "AD_Org_ID";
 	    public static final String PARAM_isTest = "IsTest";
 	   public static final String PARAM_HR_Period_ID = "HR_Period_ID";
 	
        /** Payroll Process */ 
        private int                     m_HR_Process_ID = 0;
        private int 					m_HR_Period_ID = 0;
        private int                     m_AD_Org_ID = 0;
        private String   	 			m_isTest = "";
        
 	         
 	        @Override 
 	        protected void prepare() 
 	        { 
                for (ProcessInfoParameter para : getParameter()) 
                { 
                    String name = para.getParameterName(); 
                    if (para.getParameter() == null) 
                    { 
                            log.fine("Null Parameter: " + name); 
                    }
                    else if (name.equals(PARAM_HR_Period_ID))
                    { 
                        m_HR_Period_ID = para.getParameterAsInt(); 
                    }
                    else if (name.equals(PARAM_HR_Process_ID)) 
                    { 
                            m_HR_Process_ID = para.getParameterAsInt(); 
                    } 
                    else if (name.equals(PARAM_AD_Org_ID)) 
                    { 
                            m_AD_Org_ID = para.getParameterAsInt(); 
                    }
                    else if (name.equals(PARAM_isTest)) 
        	        { 
                    	m_isTest = para.getParameter().toString(); 
        	        }
                    else 
                    { 
                            log.log(Level.SEVERE, "Unknown Parameter: " + name); 
                    } 
                } 
 	        } 
 	         
 	        @Override 
 	        protected String doIt() throws Exception 
 	        { 
 	        	/** First delete all previous record for selected process  
 	        	If the process is in test mode, then fetch from T_HR_Movement, else fetch from HR_Movement 
 	        	*/
 	        	String TableName = "";
 	        	if(m_isTest.equals("Y"))
 	        		TableName = "T_HR_Movement";
 	        	else 
 	        		TableName = "HR_Movement";
 	        		
 	        	String sql = "DELETE FROM T_HR_Payslip tp WHERE tp.AD_Client_ID = "+getAD_Client_ID();
 	        	if(m_HR_Period_ID > 0)
 	        		sql += " AND tp.HR_Process_ID = "+m_HR_Process_ID;
 	        	if(m_HR_Process_ID > 0)
 	        		sql += " AND tp.HR_Process_ID = "+m_HR_Process_ID;
 	        	if(m_AD_Org_ID > 0)
 	        		sql += " AND tp.AD_Org_ID = "+m_AD_Org_ID;
 	        	if(m_HR_Period_ID > 0)
 	        		sql += " AND tp.HR_Process_ID IN (SElECT HR_Process_ID " +
 	        			   " FROM HR_Process p " +
 	        			   " WHERE p.HR_Process_ID = tp.HR_Process_ID " +
 	        			   " AND p.HR_Period_ID = "+m_HR_Period_ID+")";
 	        	
 	        	int no = DB.executeUpdate(sql,get_TrxName());
 	        	log.fine(no+" Entry deleted from Table_ID="+getTable_ID());
 	        	/** Deletion end */
 	        		
 	        	int created = 0;
 	        	//change joining -- use query 1
 	        	sql = "SELECT Distinct bp.C_BPartner_ID " +
 	        		  " FROM "+TableName+" mv " +
 	        		  " JOIN C_BPartner bp ON (mv.C_BPartner_ID = bp.C_BPartner_ID) " +
 	        		  " JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID) " +
 	        		  " JOIN HR_Process p ON (mv.HR_Process_ID = p.HR_Process_ID) " +
 	        		  " WHERE  " +
 	        		  " mv.AD_Client_ID = "+getAD_Client_ID();
	        	if(m_HR_Process_ID > 0)
 	        		sql += " AND p.HR_Process_ID = "+m_HR_Process_ID;
 	        	if(m_AD_Org_ID > 0)
 	        		sql += " AND bp.AD_Org_ID = "+m_AD_Org_ID;
 	        	if(m_HR_Period_ID > 0)
 	        		sql += " AND p.HR_Period_ID = "+m_HR_Period_ID;
 	        	
 	        	PreparedStatement pstmt = null;
 	 	   		try
 	 	   		{
 	 	   			pstmt = DB.prepareStatement (sql, get_TrxName());
 	 	   			ResultSet rs = pstmt.executeQuery ();
 	 	   			while (rs.next ())
 	 	   			{
 	 	   				String Sign = "";
	 	   				int C_BPartner_ID = rs.getInt("C_BPartner_ID");
 	 	   				//Decide which has more entry , debit or credit 
 	 	   				String sql2 ="SELECT COUNT(c.HR_Concept_ID) " +
 	 	   						" FROM "+TableName+" mv " +
 	 	   						" JOIN C_BPartner bp ON (mv.C_BPartner_ID = bp.C_BPartner_ID) " +
 	 	   						" JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID) " +
 	 	   						" JOIN HR_Process p ON (mv.HR_Process_ID = p.HR_Process_ID) " +
 	 	   						" WHERE  " +
 	 	   						" mv.AD_Client_ID = "+getAD_Client_ID() +
 	 	   						" AND c.accountSign ='D'" + 
 	 	   						" AND bp.C_BPartner_ID = "+C_BPartner_ID;
	 	 	   			if(m_HR_Process_ID > 0)
	 	 	        		sql2 += " AND p.HR_Process_ID = "+m_HR_Process_ID;
	 	 	   			if(m_AD_Org_ID > 0)
	 	 	   				sql2 += " AND bp.AD_Org_ID = "+m_AD_Org_ID;
	 	 	   			if(m_HR_Period_ID > 0)
	 	 	   				sql2 += " AND p.HR_Period_ID = "+m_HR_Period_ID;
	 	 	   			sql2 += " GROUP BY bp.C_BPartner_ID";
	 	 	        	int d = DB.getSQLValue(get_TrxName(), sql2);
 	 	   			
	 	 	        	sql2 ="SELECT COUNT(c.HR_Concept_ID) " +
	   						" FROM "+TableName+" mv " +
	   						" JOIN C_BPartner bp ON (mv.C_BPartner_ID = bp.C_BPartner_ID) " +
	   						" JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID) " +
	   						" JOIN HR_Process p ON (mv.HR_Process_ID = p.HR_Process_ID) " +
	   						" WHERE  " +
	   						" mv.AD_Client_ID = "+getAD_Client_ID() +
	   						" AND c.accountSign ='C'" + 
	   						" AND bp.C_BPartner_ID = "+C_BPartner_ID;
		 	   			if(m_HR_Process_ID > 0)
		 	        		sql2 += " AND p.HR_Process_ID = "+m_HR_Process_ID;
		 	   			if(m_AD_Org_ID > 0)
		 	   				sql2 += " AND bp.AD_Org_ID = "+m_AD_Org_ID;
		 	   			if(m_HR_Period_ID > 0)
		 	   				sql2 += " AND p.HR_Period_ID = "+m_HR_Period_ID;
		 	   			sql2 += " GROUP BY bp.C_BPartner_ID";
	 	        	
 	 	   				int c = DB.getSQLValue(get_TrxName(), sql2);
 	 	   				
 	 	   				// If more debits then insert debits first, else insert credit first 
 	 	   				if( d > c)
 	 	   				{
 	 	   					Sign = X_HR_Concept.ACCOUNTSIGN_Debit;  
 	 	   				}
 	 	   				else
 	 	   				{
 	 	   					Sign = X_HR_Concept.ACCOUNTSIGN_Credit; 
 	 	   				} 
 	 	   				
 	 	   				sql2 = "SELECT bp.AD_Org_ID,bp.value,c.accountSign,c.name,mv.amount,mv."+TableName+"_ID,p.HR_Process_ID " +
 	 	   						"FROM "+TableName+" mv JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID ) " +
 	 	   						"JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID ) " +
 	 	   						"JOIN HR_Employee e ON (mv.C_BPartner_ID  = e.C_BPartner_ID) " +
 	 	   						"JOIN HR_Period pd ON (p.HR_Period_ID = pd.HR_Period_ID ) " +
 	 	   						"JOIN C_BPartner bp ON (mv.C_BPartner_ID = bp.C_BPartner_ID) " +
 	 	   						"JOIN AD_Org org ON(mv.AD_Org_id = org.AD_Org_ID) " +
 	 	   						"JOIN HR_Payroll payroll ON (p.HR_Payroll_ID = payroll.HR_Payroll_ID) " +
 	 	   						"WHERE mv.AD_Client_ID = "+getAD_Client_ID();
 	 	   						if(m_HR_Process_ID > 0)
 	 	   							sql2 += " AND p.HR_Process_ID = "+m_HR_Process_ID;
 	 	   						if(m_AD_Org_ID > 0)
 	 	   							sql2 += " AND bp.AD_Org_ID = "+m_AD_Org_ID;
 	 	   						if(m_HR_Period_ID > 0)
 	 	   							sql2 += " AND p.HR_Period_ID = "+m_HR_Period_ID;
 	 	   						sql2 += " AND bp.C_BPartner_ID ="+C_BPartner_ID+
 	 	   							   " AND c.accountSign = '"+Sign+"' ORDER BY bp.value";

 	 	   				
 	 	   				int HR_Movement_ID = 0;
 	 	   				BigDecimal Amount = Env.ZERO; 
 	 	   				int T_HR_PaySlip_ID[] = new int[200];
 	 	   				int i = 0;
 	 	   				int AD_Org_ID = 0;
 	 	   				
	 	 	   			PreparedStatement pstmt2 = null;
	 	 	 	   		try
	 	 	 	   		{
	 	 	 	   			/** Movement ID for DR, Concept ID for Cr */
	 	 	 	   			pstmt2 = DB.prepareStatement (sql2, get_TrxName());
	 	 	 	   			ResultSet rs2 = pstmt2.executeQuery ();
	 	 	 	   			while (rs2.next ())
	 	 	 	   			{
	 	 	 	   				String concept = rs2.getString("Name");
	 	 	 	   				String accountSign = rs2.getString("accountsign");
	 	 	 	   				HR_Movement_ID = rs2.getInt(TableName+"_ID");
	 	 	 	   				Amount = rs2.getBigDecimal("Amount");
	 	 	 	   				AD_Org_ID = rs2.getInt("AD_Org_ID");
	 	 	 	   				
	 	 	 	   				//insert them in the temporary table
	 	 	 	   				if(accountSign.equals(X_HR_Concept.ACCOUNTSIGN_Debit))
	 	 	 	   				{
	 	 	 	   					
	 	 	 	   					X_T_HR_PaySlip ps = new X_T_HR_PaySlip(getCtx(),0,get_TrxName());
	 	 	 	   					ps.setHR_Movement_ID(HR_Movement_ID);
	 	 	 	   					ps.setConceptDr(concept);
	 	 	 	   					ps.setAmountDr(Amount);
	 	 	 	   					ps.setHR_Process_ID(rs2.getInt("HR_Process_ID"));
	 	 	 	   					ps.setAD_Org_ID(AD_Org_ID);
	 	 	 	   					if(!ps.save())
	 	 	 	   					{
	 	 	 	   						log.severe("Unable to save pay slip entry");
	 	 	 	   					}
	 	 	 	   					else
	 	 	 	   					{
	 	 	 	   						T_HR_PaySlip_ID[i++] = ps.getT_HR_PaySlip_ID();
	 	 	 	   					}
	 	 	 	   					
	 	 	 	   				}
		 	 	 	   			if(accountSign.equals(X_HR_Concept.ACCOUNTSIGN_Credit))
	 	 	 	   				{
	 	 	 	   					
	 	 	 	   					X_T_HR_PaySlip ps = new X_T_HR_PaySlip(getCtx(),0,get_TrxName());
	 	 	 	   					ps.setHR_Concept_ID(HR_Movement_ID);
	 	 	 	   					ps.setConceptCr(concept);
	 	 	 	   					ps.setAmountCr(Amount);
	 	 	 	   					ps.setHR_Process_ID(rs2.getInt("HR_Process_ID"));
	 	 	 	   					ps.setAD_Org_ID(AD_Org_ID);
	 	 	 	   					if(!ps.save())
	 	 	 	   					{
	 	 	 	   						log.severe("Unable to save pay slip entry");
	 	 	 	   					}
	 	 	 	   					else
	 	 	 	   					{
	 	 	 	   						T_HR_PaySlip_ID[i++] = ps.getT_HR_PaySlip_ID();
	 	 	 	   					}
	 	 	 	   				}

	 	 	 	   			}
	 	 	 	   			rs2.close ();
	 	 	 	   			pstmt2.close ();
	 	 	 	   		}
	 	 	 	   		catch (Exception e)
	 	 	 	   		{
	 	 	 	   			log.log(Level.SEVERE, sql, e);
	 	 	 	   		}
	 	 	 	   		finally
	 	 	 	   		{
	 	 	 	   			pstmt2 = null;
	 	 	 	   		}
	 	 	 	   		
	 	 	 	   		created += i; 
	 	 	 	   		
	 	 	 	   		/** 
	 	 	 	   		 * Now save the other part that has lower entry
	 	 	 	   		 * As long as Number of CR Lines 
	 	 	 	   		 * Now the reverse of previous d > c
	 	 	 	   		 * 
	 	 	 	   		 */
	 	 	 	   		if( d > c)
	 	   				{
	 	   					Sign = X_HR_Concept.ACCOUNTSIGN_Credit;
	 	   				}
	 	   				else
	 	   				{
	 	   					Sign = X_HR_Concept.ACCOUNTSIGN_Debit;; 
	 	   				}
 				
	 	 	 	   	sql2 = "SELECT bp.AD_Org_ID,bp.value,c.accountSign,c.name,mv.amount,mv."+TableName+"_ID,p.HR_Process_ID " +
 						"FROM "+TableName+" mv JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID ) " +
 						"JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID ) " +
 						"JOIN HR_Employee e ON (mv.C_BPartner_ID  = e.C_BPartner_ID) " +
 						"JOIN HR_Period pd ON (p.HR_Period_ID = pd.HR_Period_ID ) " +
 						"JOIN C_BPartner bp ON (mv.C_BPartner_ID = bp.C_BPartner_ID) " +
 						"JOIN AD_Org org ON(mv.AD_Org_id = org.AD_Org_ID) " +
 						"JOIN HR_Payroll payroll ON (p.HR_Payroll_ID = payroll.HR_Payroll_ID) " +
 						"WHERE mv.AD_Client_ID = "+getAD_Client_ID();
 						if(m_HR_Process_ID > 0)
 							sql2 += " AND p.HR_Process_ID = "+m_HR_Process_ID;
 						if(m_AD_Org_ID > 0)
 							sql2 += " AND bp.AD_Org_ID = "+m_AD_Org_ID;
 						if(m_HR_Period_ID > 0)
	 	 	   				sql2 += " AND p.HR_Period_ID = "+m_HR_Period_ID;
 						sql2 += " AND bp.C_BPartner_ID ="+C_BPartner_ID+
 							   " AND c.accountSign = '"+Sign+"' ORDER BY bp.value";
		 				HR_Movement_ID = 0;
		 				Amount = Env.ZERO; 
		 				i = 0;
 				
		 				pstmt2 = null;
			 	   		try
			 	   		{
			 	   			/** Movement ID for DR, Concept ID for Cr */
			 	   			pstmt2 = DB.prepareStatement (sql2, get_TrxName());
			 	   			ResultSet rs2 = pstmt2.executeQuery ();
			 	   			while (rs2.next ())
			 	   			{
			 	   				String concept = rs2.getString("Name");
			 	   				String accountSign = rs2.getString("accountSign");
			 	   				HR_Movement_ID = rs2.getInt(TableName+"_ID");
			 	   				Amount = rs2.getBigDecimal("Amount");
			 	   				AD_Org_ID = rs2.getInt("AD_Org_ID");
			 	   				
			 	   				//insert them in the temporary table
			 	   				if(accountSign.equals(X_HR_Concept.ACCOUNTSIGN_Debit))
			 	   				{
			 	   					
			 	   					X_T_HR_PaySlip ps = new X_T_HR_PaySlip(getCtx(),T_HR_PaySlip_ID[i],get_TrxName());
			 	   					ps.setHR_Movement_ID(HR_Movement_ID);
			 	   					ps.setConceptDr(concept);
			 	   					ps.setAmountDr(Amount);
			 	   					ps.setAD_Org_ID(AD_Org_ID);
			 	   					if(!ps.save())
			 	   					{
			 	   						log.severe("Unable to save pay slip entry");
			 	   					}
			 	   					else
			 	   					{
			 	   						i++;
			 	   						log.fine("T_HR_PaySlip Entry created");
			 	   					}
			 	   					
			 	   				}
			 	 	   			if(accountSign.equals(X_HR_Concept.ACCOUNTSIGN_Credit))
			 	   				{
			 	   					
			 	   					X_T_HR_PaySlip ps = new X_T_HR_PaySlip(getCtx(),T_HR_PaySlip_ID[i],get_TrxName());
			 	   					ps.setHR_Concept_ID(HR_Movement_ID);
			 	   					ps.setConceptCr(concept);
			 	   					ps.setAmountCr(Amount);
			 	   					ps.setAD_Org_ID(AD_Org_ID);
			 	   					if(!ps.save())
			 	   					{
			 	   						log.severe("Unable to save pay slip entry");
			 	   					}
			 	   					else
			 	   					{
			 	   						i++;
		 	   							log.fine("T_HR_PaySlip Entry created");
			 	   					}
			 	   				}
		
			 	   			}
			 	   			rs2.close ();
			 	   			pstmt2.close ();
			 	   		}
			 	   		catch (Exception e)
			 	   		{
			 	   			log.log(Level.SEVERE, sql2, e);
			 	   		}
			 	   		finally
			 	   		{
			 	   			pstmt2 = null;
			 	   		}

 	 	   			}
 	 	   			rs.close ();
 	 	   			pstmt.close ();
 	 	   			pstmt = null;
 	 	   		}
 	 	   		catch (Exception e)
 	 	   		{
 	 	   			log.log(Level.SEVERE, sql, e);
 	 	   		}
 	 	   		finally
 	 	   		{
 	 	   			pstmt = null;
 	 	   		}
 	        	
 	        	return created +" Temporary Payslip table entry created"; 
 	        } 
 	}
