/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
package org.compiere.acct;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAcctSchemaElement;
import org.compiere.model.MDistribution;
import org.compiere.model.MDistributionLine;
import org.compiere.model.MElementValue;
import org.compiere.model.MFactAcct;
import org.compiere.model.MOrgInfo;
import org.compiere.process.matchAllocation;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Accounting Fact for {@link Doc}.<br/>
 *  Create and save one or more {@link FactLine} for an accounting document.
 *
 *  @author 	Jorg Janke
 *  @version 	$Id: Fact.java,v 1.2 2006/07/30 00:53:33 jjanke Exp $
 *  
 *  BF [ 2789949 ] Multicurrency in matching posting
 * 	//##################### Start: T20 ##################
by sysnova
 * 
 * distribution.distribute(dLine.getAccount(), dLine.getSourceBalance(), dLine.getC_Currency_ID());
 *   this method is in 343 but in 360 qty parameter is added
 *   
 *   code added by shyamal: if Allocation data then take the allocation id and used in machAllocation code 
 *   
 * @author : RiFat  and Shyamal 01/01/2013
 * @Check INtra/Inter Cpmpany
 * AllocationMap take dicission for INtra/Inter Cpmpany
 * if AllocationMap not null Create new fact Lines and given INtra/Inter Cpmpany correctly
 * 
 * @author Muntasim
 *  @date 12 July 10
 * calculateIntercompany method to get decision for intra/inter 
	//##################### End: T20 ####################
 */
public final class Fact
{
	/**
	 *	Constructor
	 *  @param  document    pointer to document
	 *  @param  acctSchema  Account Schema to create accounts
	 *  @param  defaultPostingType  the default Posting type (actual,..) for this posting
	 */
	public Fact (Doc document, MAcctSchema acctSchema, String defaultPostingType)
	{
		m_doc = document;
		m_acctSchema = acctSchema;
		
		//##################### Start: T20 ##################
		//code added by shyamal: if Allocation data then thake the allocation id and used in machAllocation code 
		if(m_doc.getDocumentType().equals(m_doc.DOCTYPE_Allocation))
		{
			allcationHdr_ID=m_doc.get_ID(); // by shyamal
		}
		//end shyamal
		//##################### End: T20 ####################
				
		m_postingType = defaultPostingType;
		// Fix [ 1884676 ] Fact not setting transaction
		m_trxName = document.getTrxName();
		//
		if (log.isLoggable(Level.CONFIG)) log.config(toString());
	}	//	Fact

	/**	Log					*/
	private static final CLogger	log = CLogger.getCLogger(Fact.class);

	/** Document            */
	private Doc             m_doc = null;
	/** Accounting Schema   */
	private MAcctSchema	    m_acctSchema = null;
	/** Transaction			*/
	private String m_trxName;

	/** Posting Type        */
	private String		    m_postingType = null;

	/** Actual Balance Type */
	public static final String	POST_Actual = MFactAcct.POSTINGTYPE_Actual;
	/** Budget Balance Type */
	public static final String	POST_Budget = MFactAcct.POSTINGTYPE_Budget;
	/** Encumbrance Posting */
	public static final String	POST_Commitment = MFactAcct.POSTINGTYPE_Commitment;
	/** Encumbrance Posting */
	public static final String	POST_Reservation = MFactAcct.POSTINGTYPE_Reservation;

	/** Is Converted        */
	private boolean		    m_converted = false;

	/** Lines               */
	private ArrayList<FactLine>	m_lines = new ArrayList<FactLine>();

	/**
	 *  Dispose
	 */
	public void dispose()
	{
		m_lines.clear();
		m_lines = null;
	}   //  dispose

	/**
	 *	Create and convert Fact Line.
	 *  Used to create a DR and/or CR entry
	 *
	 *	@param  docLine     the document line or null
	 *  @param  account     if null, line is not created
	 *  @param  C_Currency_ID   the currency
	 *  @param  debitAmt    debit amount, can be null
	 *  @param  creditAmt  credit amount, can be null
	 *  @return Fact Line
	 */
	public FactLine createLine (DocLine docLine, MAccount account,
		int C_Currency_ID, BigDecimal debitAmt, BigDecimal creditAmt)
	{
		//  Data Check
		if (account == null)
		{
			if (log.isLoggable(Level.INFO)) log.info("No account for " + docLine 
				+ ": Amt=" + debitAmt + "/" + creditAmt 
				+ " - " + toString());			
			return null;
		}
		//
		FactLine line = new FactLine (m_doc.getCtx(), m_doc.get_Table_ID(), 
			m_doc.get_ID(),
			docLine == null ? 0 : docLine.get_ID(), m_trxName);
		//  Set Info & Account
		line.setDocumentInfo(m_doc, docLine);
		line.setPostingType(m_postingType);
		line.setAccount(m_acctSchema, account);

		//  Amounts - one needs to not zero
		if (!line.setAmtSource(C_Currency_ID, debitAmt, creditAmt))
		{
			if (docLine == null || docLine.getQty() == null || docLine.getQty().signum() == 0)
			{
				if (log.isLoggable(Level.FINE)) log.fine("Both amounts & qty = 0/Null - " + docLine		
					+ " - " + toString());			
				return null;
			}
			if (log.isLoggable(Level.FINE)) log.fine("Both amounts = 0/Null, Qty=" + docLine.getQty() + " - " + docLine		
				+ " - " + toString());			
		}
		//  Convert
		line.convert();
		//  Optionally overwrite Acct Amount
		if (docLine != null 
			&& (docLine.getAmtAcctDr() != null || docLine.getAmtAcctCr() != null))
			line.setAmtAcct(docLine.getAmtAcctDr(), docLine.getAmtAcctCr());
		//
		if (log.isLoggable(Level.FINE)) log.fine(line.toString());
		add(line);
		return line;
	}	//	createLine

	/**
	 *  Add Fact Line
	 *  @param line fact line
	 */
	public void add (FactLine line)
	{
		m_lines.add(line);
	}   //  add

	/**
	 *  Remove Fact Line
	 *  @param line fact line
	 */
	public void remove (FactLine line)
	{
		m_lines.remove(line);
	}   //  remove

	/**
	 *	Create and convert Fact Line.
	 *  Used to create either a DR or CR entry
	 *
	 *	@param  docLine     Document Line or null
	 *  @param  accountDr   Account to be used if Amt is DR balance
	 *  @param  accountCr   Account to be used if Amt is CR balance
	 *  @param  C_Currency_ID Currency
	 *  @param  Amt if negative Cr else Dr
	 *  @return FactLine
	 */
	public FactLine createLine (DocLine docLine, MAccount accountDr, MAccount accountCr,
		int C_Currency_ID, BigDecimal Amt)
	{
		if (Amt.signum() < 0)
			return createLine (docLine, accountCr, C_Currency_ID, null, Amt.abs());
		else
			return createLine (docLine, accountDr, C_Currency_ID, Amt, null);
	}   //  createLine

	/**
	 *	Create and convert Fact Line.
	 *  Used to create either a DR or CR entry
	 *
	 *	@param  docLine Document line or null
	 *  @param  account   Account to be used
	 *  @param  C_Currency_ID Currency
	 *  @param  Amt if negative Cr else Dr
	 *  @return FactLine
	 */
	public FactLine createLine (DocLine docLine, MAccount account,
		int C_Currency_ID, BigDecimal Amt)
	{
		if (Amt.signum() < 0)
			return createLine (docLine, account, C_Currency_ID, null, Amt.abs());
		else
			return createLine (docLine, account, C_Currency_ID, Amt, null);
	}   //  createLine

	/**
	 *  Is Posting Type
	 *  @param  PostingType - see POST_*
	 *  @return true if document is posting type
	 */
	public boolean isPostingType (String PostingType)
	{
		return m_postingType.equals(PostingType);
	}   //  isPostingType

	/**
	 *	Is converted
	 *  @return true if converted
	 */
	public boolean isConverted()
	{
		return m_converted;
	}	//	isConverted

	/**
	 *	Get AcctSchema
	 *  @return AcctSchema
	 */
	public MAcctSchema getAcctSchema()
	{
		return m_acctSchema;
	}	//	getAcctSchema
	
	/**
	 *	Are the lines Source Balanced
	 *  @return true if source lines balanced
	 */
	public boolean isSourceBalanced()
	{
		//AZ Goodwill
		//  Multi-Currency documents are source balanced by definition
		//  No lines -> balanced
		if (m_lines.size() == 0 || m_doc.isMultiCurrency())
			return true;
		
		// If there is more than 1 currency in fact lines, it is a multi currency doc
		ArrayList<Integer> list = new ArrayList<Integer>();
		for (int i = 0; i < m_lines.size(); i++){
			FactLine line = (FactLine)m_lines.get(i);
			if (line.getC_Currency_ID() > 0 && !list.contains(line.getC_Currency_ID()))
				list.add(line.getC_Currency_ID());
	
		}
		if (list.size() > 1 )
			return true;
				
		BigDecimal balance = getSourceBalance();
		boolean retValue = balance.signum() == 0;
		if (retValue) {
			if (log.isLoggable(Level.FINER)) log.finer(toString());
		} else {
			log.warning ("NO - Diff=" + balance + " - " + toString());
		}
		return retValue;
	}	//	isSourceBalanced

	/**
	 *	Get Source Balance Amount
	 *  @return source balance
	 */
	protected BigDecimal getSourceBalance()
	{
		BigDecimal result = Env.ZERO;
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine line = (FactLine)m_lines.get(i);
			result = result.add (line.getSourceBalance());
		}
	//	log.fine("getSourceBalance - " + result.toString());
		return result;
	}	//	getSourceBalance

	/**
	 *	Create Source Line for Suspense Balancing.<br/>
	 *  Only if Suspense Balancing is enabled and not a multi-currency document
	 *  (double check as, otherwise the rule should not have fired). <br/>
	 *  If not balanced, create balancing entry in currency of the document.
	 *  @return Balancing FactLine or null
	 */
	public FactLine balanceSource()
	{
		if (!m_acctSchema.isSuspenseBalancing() || m_doc.isMultiCurrency())
			return null;
		BigDecimal diff = getSourceBalance();
		if (log.isLoggable(Level.FINER)) log.finer("Diff=" + diff);

		//  new line
		FactLine line = new FactLine (m_doc.getCtx(), m_doc.get_Table_ID(), 
			m_doc.get_ID(), 0, m_trxName);
		line.setDocumentInfo(m_doc, null);
		line.setAD_Org_ID(m_doc.getAD_Org_ID());
		line.setPostingType(m_postingType);

		//	Account
		line.setAccount(m_acctSchema, m_acctSchema.getSuspenseBalancing_Acct());

		//  Amount
		if (diff.signum() < 0)   //  negative balance => DR
			line.setAmtSource(m_doc.getC_Currency_ID(), diff.abs(), Env.ZERO);
		else                                //  positive balance => CR
			line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, diff);
			
		//  Convert
		line.convert();
		//
		if (log.isLoggable(Level.FINE)) log.fine(line.toString());
		m_lines.add(line);
		return line;
	}   //  balancingSource
	
	/**
	 *  Are all segments balanced
	 *  @return true if segments are balanced
	 */
	public boolean isSegmentBalanced()
	{
		//  No lines -> balanced
		if (m_lines.size() == 0)
			return true;
		
		MAcctSchemaElement[] elements = m_acctSchema.getAcctSchemaElements();
		//  check all balancing segments
		for (int i = 0; i < elements.length; i++)
		{
			MAcctSchemaElement ase = elements[i];
			if (ase.isBalanced() && !isSegmentBalanced (ase.getElementType()))
				return false;
		}
		return true;
	}   //  isSegmentBalanced

	/**
	 *  Is Source Segment balanced.
	 *  @param  segmentType - see AcctSchemaElement.SEGMENT_*.<br/>
	 *  Implemented only for Org.
	 *  Other sensible candidates are Project, User1/2.
	 *  @return true if segments are balanced
	 */
	public boolean isSegmentBalanced (String segmentType)
	{
		if (segmentType.equals(MAcctSchemaElement.ELEMENTTYPE_Organization))
		{
			HashMap<Integer,BigDecimal> map = new HashMap<Integer,BigDecimal>();
			//  Add up values by organization
			for (int i = 0; i < m_lines.size(); i++)
			{
				FactLine line = (FactLine)m_lines.get(i);
				Integer key = Integer.valueOf(line.getAD_Org_ID());
				BigDecimal bal = line.getSourceBalance();
				BigDecimal oldBal = (BigDecimal)map.get(key);
				if (oldBal != null)
					bal = bal.add(oldBal);
				map.put(key, bal);
			}
			
			//  check if there are not balance entries involving multiple organizations
			Map<Integer, BigDecimal> notBalance = new HashMap<>();			
			for(Map.Entry<Integer, BigDecimal> entry : map.entrySet())
			{
				BigDecimal bal = entry.getValue();
				if (bal.signum() != 0)
				{
					notBalance.put(entry.getKey(), entry.getValue());
				}
			}
			
			if (notBalance.size() > 1)
			{
				return false;
			}
			
			if (log.isLoggable(Level.FINER)) log.finer("(" + segmentType + ") - " + toString());
			return true;
		}
		if (log.isLoggable(Level.FINER)) log.finer("(" + segmentType + ") (not checked) - " + toString());
		return true;
	}   //  isSegmentBalanced

	/**
	 *  Balance all segments.
	 *  - For all balancing segments
	 *      - For all segment values
	 *          - If balance &lt;&gt; 0 create dueTo/dueFrom line
	 *              overwriting the segment value
	 */
	public void balanceSegments()
	{
		MAcctSchemaElement[] elements = m_acctSchema.getAcctSchemaElements();
		//  check all balancing segments
		for (int i = 0; i < elements.length; i++)
		{
			MAcctSchemaElement ase = elements[i];
			if (ase.isBalanced())
				balanceSegment (ase.getElementType());
		}
	}   //  balanceSegments

	/**
	 *  Balance Source Segment
	 *  @param elementType segment element type
	 */
	/* Original code blocked for transfer adempiere to idempiere
	 * 
	private void balanceSegment (String elementType)
	{
		//  no lines -> balanced
		if (m_lines.size() == 0)
			return;

		if (log.isLoggable(Level.FINE)) log.fine ("(" + elementType + ") - " + toString());

		//  Org
		if (elementType.equals(MAcctSchemaElement.ELEMENTTYPE_Organization))
		{
			HashMap<Integer,Balance> map = new HashMap<Integer,Balance>();
			//  Add up values by key
			for (int i = 0; i < m_lines.size(); i++)
			{
				FactLine line = (FactLine)m_lines.get(i);
				Integer key = Integer.valueOf(line.getAD_Org_ID());
				Balance oldBalance = (Balance)map.get(key);
				if (oldBalance == null)
				{
					oldBalance = new Balance (line.getAmtSourceDr(), line.getAmtSourceCr());
					map.put(key, oldBalance);
				}
				else
					oldBalance.add(line.getAmtSourceDr(), line.getAmtSourceCr());
			}

			//  Create entry for non-zero element
			Iterator<Integer> keys = map.keySet().iterator();
			while (keys.hasNext())
			{
				Integer key = keys.next();
				Balance difference = map.get(key);
				if (log.isLoggable(Level.INFO)) log.info (elementType + "=" + key + ", " + difference);
				//
				if (!difference.isZeroBalance())
				{
					//  Create Balancing Entry
					FactLine line = new FactLine (m_doc.getCtx(), m_doc.get_Table_ID(), 
						m_doc.get_ID(), 0, m_trxName);
					line.setDocumentInfo(m_doc, null);
					line.setPostingType(m_postingType);
					//  Amount & Account
					if (difference.getBalance().signum() < 0)
					{
						if (difference.isReversal())
						{
							line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
							line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, difference.getPostBalance());
						}
						else
						{
							line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
							line.setAmtSource(m_doc.getC_Currency_ID(), difference.getPostBalance(), Env.ZERO);
						}
					}
					else
					{
						if (difference.isReversal())
						{
							line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
							line.setAmtSource(m_doc.getC_Currency_ID(), difference.getPostBalance(), Env.ZERO);
						}
						else
						{
							line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
							line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, difference.getPostBalance());
						}
					}
					line.convert();
					line.setAD_Org_ID(key.intValue());
					//
					m_lines.add(line);
					if (log.isLoggable(Level.FINE)) log.fine("(" + elementType + ") - " + line);
				}
			}
			map.clear();
		}
	}   //  balanceSegment
	*/
	/**
	 *	Are the lines Accounting Balanced
	 *  @return true if accounting lines are balanced
	 */
	public boolean isAcctBalanced()
	{
		//  no lines -> balanced
		if (m_lines.size() == 0)
			return true;
		BigDecimal balance = getAcctBalance();
		boolean retValue = balance.signum() == 0;
		if (retValue) {
			if (log.isLoggable(Level.FINER)) log.finer(toString());
		} else {
			log.warning("NO - Diff=" + balance + " - " + toString());
		}
		return retValue;
	}	//	isAcctBalanced

	/**
	 *	Return Accounting Balance
	 *  @return true if accounting lines are balanced
	 */
	protected BigDecimal getAcctBalance()
	{
		BigDecimal result = Env.ZERO;
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine line = (FactLine)m_lines.get(i);
			result = result.add(line.getAcctBalance());
		}
		return result;
	}	//	getAcctBalance

	/**
	 *  Balance Accounting Currency.
	 *  <pre>
	 *  If the accounting currency is not balanced,
	 *      if Currency balancing is enabled
	 *          create a new line using the currency balancing account with zero source balance
	 *      or
	 *          adjust the line with the largest balance sheet account
	 *          or if no balance sheet account exist, the line with the largest amount
	 *  </pre>
	 *  @return FactLine
	 */
	public FactLine balanceAccounting()
	{
		BigDecimal diff = getAcctBalance();		//	DR-CR
		if (log.isLoggable(Level.FINE)) log.fine("Balance=" + diff 
			+ ", CurrBal=" + m_acctSchema.isCurrencyBalancing() 
			+ " - " + toString());
		FactLine line = null;

		BigDecimal BSamount = Env.ZERO;
		FactLine BSline = null;
		BigDecimal PLamount = Env.ZERO;
		FactLine PLline = null;

		//  Find line biggest BalanceSheet or P&L line
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine l = (FactLine)m_lines.get(i);
			BigDecimal amt = l.getAcctBalance().abs();
			if (l.isBalanceSheet() && amt.compareTo(BSamount) > 0)
			{
				BSamount = amt;
				BSline = l;
			}
			else if (!l.isBalanceSheet() && amt.compareTo(PLamount) > 0)
			{
				PLamount = amt;
				PLline = l;
			}
		}
		
		//  Create Currency Balancing Entry
		if (m_acctSchema.isCurrencyBalancing())
		{
			line = new FactLine (m_doc.getCtx(), m_doc.get_Table_ID(), 
				m_doc.get_ID(), 0, m_trxName);
			line.setDocumentInfo (m_doc, null);
			line.setPostingType (m_postingType);
			line.setAD_Org_ID(m_doc.getAD_Org_ID());
			line.setAccount (m_acctSchema, m_acctSchema.getCurrencyBalancing_Acct());
			
			//  Amount
			line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, Env.ZERO);
			line.convert();
			//	Accounted
			BigDecimal drAmt = Env.ZERO;
			BigDecimal crAmt = Env.ZERO;
			boolean isDR = diff.signum() < 0;
			BigDecimal difference = diff.abs();
			if (isDR)
				drAmt = difference;
			else
				crAmt = difference;
			//	Switch sides
			boolean switchIt = BSline != null 
				&& ((BSline.isDrSourceBalance() && isDR)
					|| (!BSline.isDrSourceBalance() && !isDR));
			if (switchIt)
			{
				drAmt = Env.ZERO;
				crAmt = Env.ZERO;
				if (isDR)
					crAmt = difference.negate();
				else
					drAmt = difference.negate();
			}
			line.setAmtAcct(drAmt, crAmt);
			if (log.isLoggable(Level.FINE)) log.fine(line.toString());
			m_lines.add(line);
		}
		else	//  Adjust biggest (Balance Sheet) line amount
		{
			if (BSline != null)
				line = BSline;
			else
				line = PLline;
			if (line == null)
				log.severe ("No Line found");
			else
			{
				if (log.isLoggable(Level.FINE)) log.fine("Adjusting Amt=" + diff + "; Line=" + line);
				line.currencyCorrect(diff);
				if (log.isLoggable(Level.FINE)) log.fine(line.toString());
			}
		}   //  correct biggest amount

		return line;
	}   //  balanceAccounting

	/**
	 * 	Check Accounts of Fact Lines
	 *	@return true if success
	 */
	public boolean checkAccounts()
	{
		//  no lines -> nothing to distribute
		if (m_lines.size() == 0)
			return true;
		
		//	For all fact lines
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine line = (FactLine)m_lines.get(i);
			MAccount account = line.getAccount();
			if (account == null)
			{
				log.warning("No Account for " + line);
				return false;
			}
			MElementValue ev = account.getAccount();
			if (ev == null)
			{
				log.warning("No Element Value for " + account 
					+ ": " + line);
				m_doc.p_Error = account.toString();
				return false;
			}
			if (ev.isSummary())
			{
				log.warning("Cannot post to Summary Account " + ev 
					+ ": " + line);
				m_doc.p_Error = ev.toString();
				return false;
			}
			if (!ev.isActive())
			{
				log.warning("Cannot post to Inactive Account " + ev 
					+ ": " + line);
				m_doc.p_Error = ev.toString();
				return false;
			}

		}	//	for all lines
		
		return true;
	}	//	checkAccounts
	
	/**
	 * 	GL Distribution of Fact Lines
	 *	@return true if success
	 */
	public boolean distribute()
	{
		//  no lines -> nothing to distribute
		if (m_lines.size() == 0)
			return true;
		
		ArrayList<FactLine> newLines = new ArrayList<FactLine>();
		//	For all fact lines
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine dLine = (FactLine)m_lines.get(i);
			MDistribution[] distributions = MDistribution.get (dLine.getAccount(), 
				m_postingType, m_doc.getC_DocType_ID(), dLine.getDateAcct(),m_doc.getAD_Org_ID()); //,m_doc.getAD_Org_ID() added by sysnova
							
			//	No Distribution for this line
			//AZ Goodwill
			//The above "get" only work in GL Journal because it's using ValidCombination Account
			if (distributions == null || distributions.length == 0)
			{
				distributions = MDistribution.get (dLine.getCtx(), dLine.getC_AcctSchema_ID(),
					m_postingType, m_doc.getC_DocType_ID(), dLine.getDateAcct(),
					dLine.getAD_Org_ID(), dLine.getAccount_ID(),
					dLine.getM_Product_ID(), dLine.getC_BPartner_ID(), dLine.getC_Project_ID(),
					dLine.getC_Campaign_ID(), dLine.getC_Activity_ID(), dLine.getAD_OrgTrx_ID(),
					dLine.getC_SalesRegion_ID(), dLine.getC_LocTo_ID(), dLine.getC_LocFrom_ID(),
					dLine.getUser1_ID(), dLine.getUser2_ID());
				if (distributions == null || distributions.length == 0)
					continue;
			}
			//end AZ
			//	Just the first
			if (distributions.length > 1)
				log.warning("More than one Distribution for " + dLine.getAccount());
			MDistribution distribution = distributions[0];

			// FR 2685367 - GL Distribution delete line instead reverse
			if (distribution.isCreateReversal()) {
				//	Add Reversal
				FactLine reversal = dLine.reverse(distribution.getName());
				if (log.isLoggable(Level.INFO)) log.info("Reversal=" + reversal);
				newLines.add(reversal);		//	saved in postCommit
			} else {
				// delete the line being distributed
				m_lines.remove(i);    // or it could be m_lines.remove(dLine);
				i--;
			}

			//	Prepare
			distribution.distribute(dLine.getAccount(), dLine.getSourceBalance(), dLine.getQty(), dLine.getC_Currency_ID());
			MDistributionLine[] lines = distribution.getLines(false);
			for (int j = 0; j < lines.length; j++)
			{
				MDistributionLine dl = lines[j];
				if (!dl.isActive() || dl.getAmt().signum() == 0)
					continue;
				FactLine factLine = new FactLine (m_doc.getCtx(), m_doc.get_Table_ID(),
					m_doc.get_ID(), dLine.getLine_ID(), m_trxName);
				//  Set Info & Account
				factLine.setDocumentInfo(m_doc, dLine.getDocLine());
				factLine.setDescription(dLine.getDescription());
				factLine.setAccount(m_acctSchema, dl.getAccount());
				factLine.setPostingType(m_postingType);
				if (dl.isOverwriteOrg())	//	set Org explicitly
					factLine.setAD_Org_ID(dl.getOrg_ID());
				else
					factLine.setAD_Org_ID(dLine.getAD_Org_ID());
				// Silvano - freepath - F3P - Bug#2904994 Fact distribtution only overwriting Org
				if(dl.isOverwriteAcct())
					factLine.setAccount_ID(dl.getAccount_ID());
				else
					factLine.setAccount_ID(dLine.getAccount_ID());
				if(dl.isOverwriteActivity())
					factLine.setC_Activity_ID(dl.getC_Activity_ID());
				else
					factLine.setC_Activity_ID(dLine.getC_Activity_ID());
				if(dl.isOverwriteBPartner())
					factLine.setC_BPartner_ID(dl.getC_BPartner_ID());
				else
					factLine.setC_BPartner_ID(dLine.getC_BPartner_ID());
				if(dl.isOverwriteCampaign())
					factLine.setC_Campaign_ID(dl.getC_Campaign_ID());
				else
					factLine.setC_Campaign_ID(dLine.getC_Campaign_ID());
				if(dl.isOverwriteLocFrom())
					factLine.setC_LocFrom_ID(dl.getC_LocFrom_ID());
				else
					factLine.setC_LocFrom_ID(dLine.getC_LocFrom_ID());
				if(dl.isOverwriteLocTo())
					factLine.setC_LocTo_ID(dl.getC_LocTo_ID());
				else
					factLine.setC_LocTo_ID(dLine.getC_LocTo_ID());
				if(dl.isOverwriteOrgTrx())
					factLine.setAD_OrgTrx_ID(dl.getAD_OrgTrx_ID());
				else
					factLine.setAD_OrgTrx_ID(dLine.getAD_OrgTrx_ID());
				if(dl.isOverwriteProduct())
					factLine.setM_Product_ID(dl.getM_Product_ID());
				else
					factLine.setM_Product_ID(dLine.getM_Product_ID());
				if(dl.isOverwriteProject())
					factLine.setC_Project_ID(dl.getC_Project_ID());
				else
					factLine.setC_Project_ID(dLine.getC_Project_ID());
				if(dl.isOverwriteSalesRegion())
					factLine.setC_SalesRegion_ID(dl.getC_SalesRegion_ID());
				else
					factLine.setC_SalesRegion_ID(dLine.getC_SalesRegion_ID());
				if(dl.isOverwriteUser1())				
					factLine.setUser1_ID(dl.getUser1_ID());
				else
					factLine.setUser1_ID(dLine.getUser1_ID());
				if(dl.isOverwriteUser2())				
					factLine.setUser2_ID(dl.getUser2_ID());					
				else
					factLine.setUser2_ID(dLine.getUser2_ID());
				factLine.setUserElement1_ID(dLine.getUserElement1_ID());
				factLine.setUserElement2_ID(dLine.getUserElement2_ID());
				// F3P end
				//
				if (dLine.getAmtAcctCr().signum() != 0) // isCredit
					factLine.setAmtSource(dLine.getC_Currency_ID(), null, dl.getAmt().negate());
				else
					factLine.setAmtSource(dLine.getC_Currency_ID(), dl.getAmt(), null);
				factLine.setQty(dl.getQty());
				//  Convert
				factLine.convert();
				//
				String description = distribution.getName() + " #" + dl.getLine();
				if (dl.getDescription() != null)
					description += " - " + dl.getDescription();
				factLine.addDescription(description);
				//
				if (log.isLoggable(Level.INFO)) log.info(factLine.toString());
				newLines.add(factLine);
				
				//##################### Start: T20 ##################
				glORnot=j;                ///by shyamal 
				//##################### End: T20 ####################
			}
		}	//	for all lines
		
		//	Add Lines
		for (int i = 0; i < newLines.size(); i++)
			m_lines.add(newLines.get(i));
		
		return true;
	}	//	distribute	
	
	/**
	 * String representation
	 * @return String
	 */
	public String toString()
	{
		StringBuilder sb = new StringBuilder("Fact[");
		sb.append(m_doc.toString());
		sb.append(",").append(m_acctSchema.toString());
		sb.append(",PostType=").append(m_postingType);
		sb.append("]");
		return sb.toString();
	}	//	toString

	/**
	 *	Get Lines
	 *  @return FactLine Array
	 */
	public FactLine[] getLines()
	{
		FactLine[] temp = new FactLine[m_lines.size()];
		m_lines.toArray(temp);
		return temp;
	}	//	getLines

	/**
	 *  Save Fact Lines
	 *  @param trxName transaction
	 *  @return true if all lines were saved
	 */
	public boolean save (String trxName)
	{
		m_trxName = trxName;
		//  save Lines
		for (int i = 0; i < m_lines.size(); i++)
		{
			FactLine fl = (FactLine)m_lines.get(i);
			if (!fl.save(trxName))  //  abort on first error
				return false;
		}
		return true;
	}   //  commit

	/**
	 * 	Get Transaction Name
	 *	@return trx nam
	 */
	public String get_TrxName() 
	{
		return m_trxName;
	}	//	getTrxName

	/**
	 * 	Set Transaction name
	 * 	@param trxName
	 */
	@SuppressWarnings("unused")
	private void set_TrxName(String trxName) 
	{
		m_trxName = trxName;
	}	//	set_TrxName

	/**
	 * 	Fact Balance Utility
	 *	
	 *  @author Jorg Janke
	 *  @version $Id: Fact.java,v 1.2 2006/07/30 00:53:33 jjanke Exp $
	 */
	public static class Balance
	{
		/**
		 *	@param dr DR
		 *	@param cr CR
		 */
		public Balance (BigDecimal dr, BigDecimal cr)
		{
			DR = dr;
			CR = cr;
		}
		
		/** DR Amount	*/
		public BigDecimal DR = Env.ZERO;
		/** CR Amount	*/
		public BigDecimal CR = Env.ZERO;
		
		/**
		 * 	Add 
		 *	@param dr DR
		 *	@param cr CR
		 */
		public void add (BigDecimal dr, BigDecimal cr)
		{
			DR = DR.add(dr);
			CR = CR.add(cr);
		}
		
		/**
		 * 	Get Balance
		 *	@return balance
		 */
		public BigDecimal getBalance()
		{
			return DR.subtract(CR);
		}	//	getBalance
		
		/**
		 * 	Get Post Balance
		 *	@return absolute balance - negative if reversal
		 */
		public BigDecimal getPostBalance()
		{
			BigDecimal bd = getBalance().abs();
			if (isReversal())
				return bd.negate();
			return bd;
		}	//	getPostBalance

		/**
		 * 	Zero Balance
		 *	@return true if 0
		 */
		public boolean isZeroBalance()
		{
			return getBalance().signum() == 0;
		}	//	isZeroBalance
		
		/**
		 * 	Reversal
		 *	@return true if both DR/CR are negative or zero
		 */
		public boolean isReversal()
		{
			return DR.signum() <= 0 && CR.signum() <= 0;
		}	//	isReversal
		
		/**
		 * 	String Representation
		 *	@return info
		 */
		public String toString ()
		{
			StringBuilder sb = new StringBuilder ("Balance[");
			sb.append ("DR=").append(DR)
				.append ("-CR=").append(CR)
				.append(" = ").append(getBalance())
				.append ("]");
			return sb.toString ();
		} //	toString
		
	}	//	Balance
	
	//sysnova
	//##################### Start: T20 ##################	
	int allcationHdr_ID = 0;
	int glORnot = 0;

	// ##################### End: T20 ####################
	private void balanceSegment(String elementType) {

		SortedMap AllocationMap = new TreeMap();

		// no lines -> balanced
		if (m_lines.size() == 0)
			return;

		log.fine("(" + elementType + ") - " + toString());

		// Org
		/**
		 * @author : RiFat and Shyamal 01/01/2013
		 * @Check INtra/Inter Cpmpany AllocationMap take dicission for INtra/Inter
		 *        Cpmpany if AllocationMap not null Create new fact Lines and given
		 *        INtra/Inter Cpmpany correctly
		 * 
		 */
		if (elementType.equals(MAcctSchemaElement.ELEMENTTYPE_Organization)) {
			matchAllocation auto = new matchAllocation();
			try {
				if (glORnot != 0) {
					AllocationMap.clear();// new TreeMap();
					glORnot = 0;
				} else {
					AllocationMap = (SortedMap) auto.matchPayment(allcationHdr_ID);// (allcationHdr_ID);
				}
			} catch (Exception e) {
				// TODO: handle exception
			}

			if (AllocationMap.size() != 0) {
				HashMap<Integer, Balance> map = new HashMap<Integer, Balance>();
				// Add up values by key

				int m_lines_size = m_lines.size() - 1;
				for (int i = 0; i <= m_lines_size; i++) {
					int m_line_size = m_lines.size();
					FactLine fact_Line = (FactLine) m_lines.get(i);
					// fact_Line.getElementType();
					String accountType = fact_Line.getAccount().getAccountType();

					if ((accountType.compareTo("E") == 0) || (accountType.compareTo("R") == 0)) {
						System.out.println(accountType);
						continue;
					}
					int doc_org_ID = 0;
					int match_org_ID = 0;
					int org_ID_Fst = 0;
					int org_ID_Lst = 0;
					BigDecimal tot_list_amount = Env.ZERO;
					BigDecimal list_amount = Env.ZERO;
					Integer fact_Line_ID = new Integer(fact_Line.getLine_ID());

					Iterator AllocationAllLines = AllocationMap.keySet().iterator();
					while (AllocationAllLines.hasNext()) {
						ArrayList val = null;
						Object linekey = AllocationAllLines.next();
						int m_allocationLine_id = Integer.parseInt(((String) linekey));
						if (m_allocationLine_id == fact_Line_ID) {
							val = (ArrayList) AllocationMap.get(linekey);
							for (int a = 0; a < val.size(); a++) {
								Vector v = null;
								if (val.get(a) != null) {
									BigDecimal AmtDr = Env.ZERO;
									AmtDr = fact_Line.getAmtSourceDr();
									BigDecimal AmtCr = Env.ZERO;
									AmtCr = fact_Line.getAmtSourceCr();
									if (AmtDr.compareTo(Env.ZERO) == 1) {
										if (AmtDr.compareTo(tot_list_amount) == 0) {
											break;
										}
									}
									if (AmtCr.compareTo(Env.ZERO) == 1) {
										if (AmtCr.compareTo(tot_list_amount) == 0) {
											break;
										}
									}

									v = (Vector) val.get(a);
									String org_ID_First = (String) v.get(0);
									org_ID_Fst = Integer.parseInt(org_ID_First);
									String org_ID_Last = (String) v.get(1);
									org_ID_Lst = Integer.parseInt(org_ID_Last);
									// String amount=(String)v.get(3);
									list_amount = (BigDecimal) v.get(3);
									tot_list_amount = tot_list_amount.add(list_amount.abs());
								}
								if (org_ID_Fst == fact_Line.getAD_Org_ID()) {
									match_org_ID = org_ID_Lst;
									doc_org_ID = org_ID_Fst;
								} else {
									match_org_ID = org_ID_Fst;
									doc_org_ID = org_ID_Lst;
								}
								/// }
								/// }
								/// }
								map.clear();
								Balance oldBalance = new Balance(fact_Line.getAmtSourceDr(),
										fact_Line.getAmtSourceCr());
								BigDecimal AmtSourceDr = Env.ZERO;
								AmtSourceDr = fact_Line.getAmtSourceDr();
								BigDecimal AmtSourceCr = Env.ZERO;
								AmtSourceCr = fact_Line.getAmtSourceCr();
								if (AmtSourceDr.compareTo(Env.ZERO) == 0) {
									Balance balance = new Balance(Env.ZERO, list_amount.abs());
									map.put(doc_org_ID, balance);
								} else {
									Balance balance = new Balance(list_amount.abs(), Env.ZERO);
									map.put(doc_org_ID, balance);
								}
								// Create entry for non-zero element
								Iterator keys = map.keySet().iterator();
								while (keys.hasNext()) {

									Integer key = (Integer) keys.next();

									// 13 July 10
									Balance intraBalance_prev = new Balance(Env.ZERO, Env.ZERO);
									Balance interBalance_prev = new Balance(Env.ZERO, Env.ZERO);
									/// if(m_doc.getAD_Org_ID()==key.intValue())
									if (match_org_ID == key.intValue()) {
										HashMap h = new HashMap();
										h = map;
										Iterator h_keys = h.keySet().iterator();
										while (h_keys.hasNext()) {
											Integer h_key = (Integer) h_keys.next();
											if (h_key.intValue() != key) {
												Balance bal = (Balance) map.get(h_key);
												// System.out.println("Balance::"+bal.toString());
												boolean calculateIntercompany = calculateIntercompany(key.intValue(),
														h_key.intValue()); // 14 July 10
												// System.out.println("h_key.intValue()::"+h_key.intValue()+"key.intValue()::"+key.intValue());
												if (calculateIntercompany)// 14 July 10
												{
													interBalance_prev.add(bal.DR, bal.CR);
												} else {
													intraBalance_prev.add(bal.DR, bal.CR);
												}
											}
										}
										Balance intraBalance = new Balance(Env.ZERO, Env.ZERO);
										Balance interBalance = new Balance(Env.ZERO, Env.ZERO);

										BigDecimal dr1 = Env.ZERO;
										BigDecimal cr1 = Env.ZERO;
										dr1 = intraBalance_prev.DR;
										cr1 = intraBalance_prev.CR;
										intraBalance = new Balance(cr1, dr1);

										dr1 = Env.ZERO;
										cr1 = Env.ZERO;

										dr1 = interBalance_prev.DR;
										cr1 = interBalance_prev.CR;
										interBalance = new Balance(cr1, dr1);
										Balance difference = (Balance) map.get(key);
										// System.out.println("Balance::"+difference.toString());
										// System.out.println("Balance.getBalance()::"+difference.getBalance());
										log.info(elementType + "=" + key + ", " + difference);
										// System.out.println(elementType + "YYYYYYYYY=" + key + ", " + difference);

										if (!intraBalance.isZeroBalance()) {
											// Create Balancing Entry
											FactLine line = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(),
													m_doc.get_ID(), 0, m_trxName);
											line.setDocumentInfo(m_doc, null);
											line.setPostingType(m_postingType);
											// Amount & Account

											if (intraBalance.getBalance().signum() < 0) {
												// System.out.println("difference.getBalance().signum()<0:"+intraBalance.getBalance().signum());
												if (intraBalance.isReversal()) {
													line.setAccount(m_acctSchema,
															m_acctSchema.getDueToIntra_Acct(elementType));
													line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															intraBalance.getPostBalance());
												} else {
													line.setAccount(m_acctSchema,
															m_acctSchema.getDueFromIntra_Acct(elementType));
													line.setAmtSource(m_doc.getC_Currency_ID(),
															intraBalance.getPostBalance(), Env.ZERO);
												}
											} else {
												if (intraBalance.isReversal()) {
													line.setAccount(m_acctSchema,
															m_acctSchema.getDueFromIntra_Acct(elementType));
													line.setAmtSource(m_doc.getC_Currency_ID(),
															intraBalance.getPostBalance(), Env.ZERO);
												} else {
													line.setAccount(m_acctSchema,
															m_acctSchema.getDueToIntra_Acct(elementType));
													line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															intraBalance.getPostBalance());
												}
											}
											line.convert();
											line.setAD_Org_ID(key.intValue());
											//
											m_lines.add(line);
										}

										if (!interBalance.isZeroBalance()) {
											// Create Balancing Entry
											FactLine line1 = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(),
													m_doc.get_ID(), 0, m_trxName);
											line1.setDocumentInfo(m_doc, null);
											line1.setPostingType(m_postingType);
											// Amount & Account

											if (interBalance.getBalance().signum() < 0) {
												if (interBalance.isReversal()) {
													line1.setAccount(m_acctSchema,
															m_acctSchema.getDueTo_Acct(elementType));
													line1.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															interBalance.getPostBalance());
												} else {
													line1.setAccount(m_acctSchema,
															m_acctSchema.getDueFrom_Acct(elementType));
													line1.setAmtSource(m_doc.getC_Currency_ID(),
															interBalance.getPostBalance(), Env.ZERO);
												}
											} else {
												if (interBalance.isReversal()) {
													line1.setAccount(m_acctSchema,
															m_acctSchema.getDueFrom_Acct(elementType));
													line1.setAmtSource(m_doc.getC_Currency_ID(),
															interBalance.getPostBalance(), Env.ZERO);
												} else {
													line1.setAccount(m_acctSchema,
															m_acctSchema.getDueTo_Acct(elementType));
													line1.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															interBalance.getPostBalance());
												}
											}
											line1.convert();
											line1.setAD_Org_ID(key.intValue());
											//
											m_lines.add(line1);
										}
									} else {
										/// boolean
										/// calculateIntercompany=calculateIntercompany(m_doc.getAD_Org_ID(),key.intValue());
										boolean calculateIntercompany = calculateIntercompany(match_org_ID,
												key.intValue());
										Balance difference = (Balance) map.get(key);
										log.info(elementType + "=" + key + ", " + difference);
										// System.out.println(elementType + "=" + key + ", " + difference);
										//
										if (!difference.isZeroBalance()) {
											// Create Balancing Entry
											FactLine line = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(),
													m_doc.get_ID(), 0, m_trxName);
											line.setDocumentInfo(m_doc, null);
											line.setPostingType(m_postingType);
											// Amount & Account

											if (difference.getBalance().signum() < 0) {
												// System.out.println("difference.getBalance().signum()<0:"+difference.getBalance().signum());
												if (difference.isReversal()) {
													// System.out.println("difference.isReversal()
													// reversal"+difference.isReversal());
													// Muntasim 16 Nov
													// line.setAccount(m_acctSchema,
													// m_acctSchema.getDueTo_Acct(elementType));
													if (calculateIntercompany) {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueTo_Acct(elementType));
													} else {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueToIntra_Acct(elementType));
													}
													line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															difference.getPostBalance());
												} else {
													// Muntasim 16 Nov
													// line.setAccount(m_acctSchema,
													// m_acctSchema.getDueFrom_Acct(elementType));
													// Not reversal
													// System.out.println("difference.isReversal() Not
													// reversal"+difference.isReversal());
													if (calculateIntercompany) {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueFrom_Acct(elementType));
													} else {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueFromIntra_Acct(elementType));
													}

													line.setAmtSource(m_doc.getC_Currency_ID(),
															difference.getPostBalance(), Env.ZERO);
												}
											} else {
												// System.out.println("difference.getBalance().signum()>0:"+difference.getBalance().signum());
												if (difference.isReversal()) {
													// Muntasim 16 Nov
													// line.setAccount(m_acctSchema,
													// m_acctSchema.getDueFrom_Acct(elementType));
													// System.out.println("difference.isReversal()
													// reversal"+difference.isReversal());
													if (calculateIntercompany) {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueFrom_Acct(elementType));
													} else {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueFromIntra_Acct(elementType));
													}
													line.setAmtSource(m_doc.getC_Currency_ID(),
															difference.getPostBalance(), Env.ZERO);
												} else {
													// Muntasim 16 Nov
													// line.setAccount(m_acctSchema,
													// m_acctSchema.getDueTo_Acct(elementType));
													// System.out.println("difference.isReversal() Not
													// reversal"+difference.isReversal());
													if (calculateIntercompany) {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueTo_Acct(elementType));
													} else {
														line.setAccount(m_acctSchema,
																m_acctSchema.getDueToIntra_Acct(elementType));
													}

													line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
															difference.getPostBalance());
												}
											}
											line.convert();
											line.setAD_Org_ID(key.intValue());
											//
											m_lines.add(line);
											log.fine("(" + elementType + ") - " + line);
										}
									}
								}
							}
						}
					}
				}
				//
				// add sussespend Balance
				HashMap<Integer, BigDecimal> balmap = new HashMap<Integer, BigDecimal>();
				BigDecimal dr1 = Env.ZERO;
				BigDecimal cr1 = Env.ZERO;
				// Add up values by key SuspenseBalancing
				for (int i = 0; i < m_lines.size(); i++) {
					FactLine line = (FactLine) m_lines.get(i);
					Integer key = new Integer(line.getAD_Org_ID());
					BigDecimal bal = line.getSourceBalance();
					BigDecimal oldBal = (BigDecimal) balmap.get(key);
					if (oldBal != null)
						bal = bal.add(oldBal);
					balmap.put(key, bal);
					// System.out.println("Add Key=" + key + ", Bal=" + bal + " <- " + line);
				}
				// check if all keys are zero
				Iterator values = balmap.values().iterator();
				Iterator keys = balmap.keySet().iterator();
				while (values.hasNext()) {
					keys.hasNext();
					BigDecimal bal = (BigDecimal) values.next();
					Integer key = (Integer) keys.next();
					if (bal.signum() != 0) {
						FactLine line = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(), m_doc.get_ID(), 0,
								m_trxName);
						line.setDocumentInfo(m_doc, null);
						line.setPostingType(m_postingType);
						line.setAccount(m_acctSchema, m_acctSchema.getSuspenseBalancing_Acct());
						line.setAD_Org_ID(key.intValue());
						// line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,Env.ZERO);
						if (bal.compareTo(Env.ZERO) == 1) {

							line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, bal.abs());
						} else {

							line.setAmtSource(m_doc.getC_Currency_ID(), bal.abs(), Env.ZERO);
						}
						line.convert();
						m_lines.add(line);
					}
				}
				balmap.clear();
				// end SuspenseBalancing
			} /// end AllocationMap is not null
			else {

				HashMap<Integer, Balance> map = new HashMap<Integer, Balance>();
				// Add up values by key
				for (int i = 0; i < m_lines.size(); i++) {
					FactLine line = (FactLine) m_lines.get(i);
					Integer key = new Integer(line.getAD_Org_ID());
					// BigDecimal balance = line.getSourceBalance();
					Balance oldBalance = (Balance) map.get(key);
					if (oldBalance == null) {
						oldBalance = new Balance(line.getAmtSourceDr(), line.getAmtSourceCr());
						map.put(key, oldBalance);
					} else
						oldBalance.add(line.getAmtSourceDr(), line.getAmtSourceCr());
					// log.info ("Key=" + key + ", Balance=" + balance + " - " + line);
				}

				// Create entry for non-zero element
				Iterator keys = map.keySet().iterator();
				while (keys.hasNext()) {
					Integer key = (Integer) keys.next();

					// 13 July 10
					Balance intraBalance_prev = new Balance(Env.ZERO, Env.ZERO);
					Balance interBalance_prev = new Balance(Env.ZERO, Env.ZERO);
					if (m_doc.getAD_Org_ID() == key.intValue()) {
						HashMap h = new HashMap();
						h = map;
						Iterator h_keys = h.keySet().iterator();
						while (h_keys.hasNext()) {
							Integer h_key = (Integer) h_keys.next();
							if (h_key.intValue() != key) {
								Balance bal = (Balance) map.get(h_key);
								// System.out.println("Balance::"+bal.toString());
								boolean calculateIntercompany = calculateIntercompany(key.intValue(), h_key.intValue()); // 14
																															// July
																															// 10
								// System.out.println("h_key.intValue()::"+h_key.intValue()+"key.intValue()::"+key.intValue());
								if (calculateIntercompany)// 14 July 10
								{
									interBalance_prev.add(bal.DR, bal.CR);
								} else {
									intraBalance_prev.add(bal.DR, bal.CR);
								}
							}
						}

						// System.out.println("intraBalance_prev::"+intraBalance_prev.toString());
						// System.out.println("interBalance_prev::"+interBalance_prev.toString());

						// System.out.println("intraBalance_prev.getBalance()::"+intraBalance_prev.getBalance());
						// System.out.println("interBalance_prev.getBalance()::"+interBalance_prev.getBalance());

						Balance intraBalance = new Balance(Env.ZERO, Env.ZERO);
						Balance interBalance = new Balance(Env.ZERO, Env.ZERO);

						BigDecimal dr1 = Env.ZERO;
						BigDecimal cr1 = Env.ZERO;
						dr1 = intraBalance_prev.DR;
						cr1 = intraBalance_prev.CR;
						intraBalance = new Balance(cr1, dr1);

						dr1 = Env.ZERO;
						cr1 = Env.ZERO;

						dr1 = interBalance_prev.DR;
						cr1 = interBalance_prev.CR;
						interBalance = new Balance(cr1, dr1);

						// System.out.println("intraBalance::"+intraBalance.toString());
						// System.out.println("interBalance::"+interBalance.toString());

						// System.out.println("intraBalance.getBalance()::"+intraBalance.getBalance());
						// System.out.println("interBalance.getBalance()::"+interBalance.getBalance());

						Balance difference = (Balance) map.get(key);
						// System.out.println("Balance::"+difference.toString());
						// System.out.println("Balance.getBalance()::"+difference.getBalance());
						log.info(elementType + "=" + key + ", " + difference);
						// System.out.println(elementType + "YYYYYYYYY=" + key + ", " + difference);

						if (!intraBalance.isZeroBalance()) {
							// Create Balancing Entry
							FactLine line = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(), m_doc.get_ID(), 0,
									m_trxName);
							line.setDocumentInfo(m_doc, null);
							line.setPostingType(m_postingType);
							// Amount & Account

							if (intraBalance.getBalance().signum() < 0) {
								// System.out.println("difference.getBalance().signum()<0:"+intraBalance.getBalance().signum());
								if (intraBalance.isReversal()) {
									line.setAccount(m_acctSchema, m_acctSchema.getDueToIntra_Acct(elementType));
									line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
											intraBalance.getPostBalance());
								} else {
									line.setAccount(m_acctSchema, m_acctSchema.getDueFromIntra_Acct(elementType));
									line.setAmtSource(m_doc.getC_Currency_ID(), intraBalance.getPostBalance(),
											Env.ZERO);
								}
							} else {
								if (intraBalance.isReversal()) {
									line.setAccount(m_acctSchema, m_acctSchema.getDueFromIntra_Acct(elementType));
									line.setAmtSource(m_doc.getC_Currency_ID(), intraBalance.getPostBalance(),
											Env.ZERO);
								} else {
									line.setAccount(m_acctSchema, m_acctSchema.getDueToIntra_Acct(elementType));
									line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
											intraBalance.getPostBalance());
								}
							}
							line.convert();
							line.setAD_Org_ID(key.intValue());
							//
							m_lines.add(line);
						}

						if (!interBalance.isZeroBalance()) {
							// Create Balancing Entry
							FactLine line1 = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(), m_doc.get_ID(), 0,
									m_trxName);
							line1.setDocumentInfo(m_doc, null);
							line1.setPostingType(m_postingType);
							// Amount & Account

							if (interBalance.getBalance().signum() < 0) {
								if (interBalance.isReversal()) {
									line1.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									line1.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
											interBalance.getPostBalance());
								} else {
									line1.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									line1.setAmtSource(m_doc.getC_Currency_ID(), interBalance.getPostBalance(),
											Env.ZERO);
								}
							} else {
								if (interBalance.isReversal()) {
									line1.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									line1.setAmtSource(m_doc.getC_Currency_ID(), interBalance.getPostBalance(),
											Env.ZERO);
								} else {
									line1.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									line1.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO,
											interBalance.getPostBalance());
								}
							}
							line1.convert();
							line1.setAD_Org_ID(key.intValue());
							//
							m_lines.add(line1);
						}
					} else {
						boolean calculateIntercompany = calculateIntercompany(m_doc.getAD_Org_ID(), key.intValue());
						Balance difference = (Balance) map.get(key);
						log.info(elementType + "=" + key + ", " + difference);
						// System.out.println(elementType + "=" + key + ", " + difference);
						//
						if (!difference.isZeroBalance()) {
							// Create Balancing Entry
							FactLine line = new FactLine(m_doc.getCtx(), m_doc.get_Table_ID(), m_doc.get_ID(), 0,
									m_trxName);
							line.setDocumentInfo(m_doc, null);
							line.setPostingType(m_postingType);
							// Amount & Account

							if (difference.getBalance().signum() < 0) {
								// System.out.println("difference.getBalance().signum()<0:"+difference.getBalance().signum());
								if (difference.isReversal()) {
									// System.out.println("difference.isReversal()
									// reversal"+difference.isReversal());
									// Muntasim 16 Nov
									// line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									if (calculateIntercompany) {
										line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									} else {
										line.setAccount(m_acctSchema, m_acctSchema.getDueToIntra_Acct(elementType));
									}
									line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, difference.getPostBalance());
								} else {
									// Muntasim 16 Nov
									// line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									// Not reversal
									// System.out.println("difference.isReversal() Not
									// reversal"+difference.isReversal());
									if (calculateIntercompany) {
										line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									} else {
										line.setAccount(m_acctSchema, m_acctSchema.getDueFromIntra_Acct(elementType));
									}

									line.setAmtSource(m_doc.getC_Currency_ID(), difference.getPostBalance(), Env.ZERO);
								}
							} else {
								// System.out.println("difference.getBalance().signum()>0:"+difference.getBalance().signum());
								if (difference.isReversal()) {
									// Muntasim 16 Nov
									// line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									// System.out.println("difference.isReversal()
									// reversal"+difference.isReversal());
									if (calculateIntercompany) {
										line.setAccount(m_acctSchema, m_acctSchema.getDueFrom_Acct(elementType));
									} else {
										line.setAccount(m_acctSchema, m_acctSchema.getDueFromIntra_Acct(elementType));
									}
									line.setAmtSource(m_doc.getC_Currency_ID(), difference.getPostBalance(), Env.ZERO);
								} else {
									// Muntasim 16 Nov
									// line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									// System.out.println("difference.isReversal() Not
									// reversal"+difference.isReversal());
									if (calculateIntercompany) {
										line.setAccount(m_acctSchema, m_acctSchema.getDueTo_Acct(elementType));
									} else {
										line.setAccount(m_acctSchema, m_acctSchema.getDueToIntra_Acct(elementType));
									}

									line.setAmtSource(m_doc.getC_Currency_ID(), Env.ZERO, difference.getPostBalance());
								}
							}
							line.convert();
							line.setAD_Org_ID(key.intValue());
							//
							m_lines.add(line);
							log.fine("(" + elementType + ") - " + line);
						}
					}

				}
				map.clear();

			}
		} /// first if end
	}

	// ##################### Start: T20 ##################

	// code added by sysnova

	/**************************************************************************
	 * canCalculateIntercompany
	 * 
	 * @return true if canCalculateIntercompany
	 * @author Muntasim
	 * @date 15 Nov 2008
	 */
	public boolean calculateIntercompany(HashMap map) {
		boolean retValue = true;
		int org_id1 = 0, org_id2 = 0;
		int parentOrgId1 = 0, parentOrgId2 = 0;
		// System.out.println("Intercom:"+map);
		Iterator keys = map.keySet().iterator();
		int count = 0;
		while (keys.hasNext()) {
			Integer key = (Integer) keys.next();
			if (count == 0) {
				org_id1 = key.intValue();
				MOrgInfo orgInfo1 = MOrgInfo.get(m_doc.getCtx(), org_id1);
				parentOrgId1 = orgInfo1.getParent_Org_ID();
			}
			if (count == 1) {
				org_id2 = key.intValue();
				MOrgInfo orgInfo2 = MOrgInfo.get(m_doc.getCtx(), org_id2);
				parentOrgId2 = orgInfo2.getParent_Org_ID();
			}
			count++;
		}

		// System.out.println("parentOrgId1:"+parentOrgId1+"parentOrgId2:"+parentOrgId2+"org_id1:"+org_id1+"org_id1=2"+org_id2);

		// if((parentOrgId1 !=0 && parentOrgId2!=0)&&(parentOrgId1==parentOrgId2))^M
		if (parentOrgId1 == parentOrgId2) {
			if (parentOrgId1 != 0 && parentOrgId2 != 0) {
				retValue = false;
			}
		} else {
			if (parentOrgId1 == 0) {
				if (parentOrgId2 == org_id1) {
					retValue = false;
				}
			} else {
				if (parentOrgId1 == org_id2) {
					retValue = false;
				}
			}

			if (parentOrgId2 == 0) {
				if (parentOrgId1 == org_id2) {
					retValue = false;
				}
			} else {
				if (parentOrgId2 == org_id1) {
					retValue = false;
				}
			}
		}
		return retValue;
	} // calculateIntercompany

	/**************************************************************************
	 * canCalculateIntercompany
	 * 
	 * @return true if canCalculateIntercompany
	 * @author Muntasim
	 * @date 12 July 10 calculateIntercompany method to get decision for intra/inter
	 */

	boolean isInter = true;
	String sql = "";

	public boolean calculateIntercompany(int doc_org_id, int line_org_id) {
		sql = "select find_interintra(" + doc_org_id + "," + line_org_id + ") ";
		int count = DB.getSQLValue(get_TrxName(), sql);
		if (count == 0)
			isInter = true;
		else if (count > 0)
			isInter = false;

		return isInter;

		/**
		 * comment by shyamal because of hard coded values.And this work is done by
		 * above postgresql function(by Mr. shohorab) find_interintra(numeric(10,0),
		 * numeric(10,0))
		 */
		/*
		 * boolean retValue =true; int org_id1=0,org_id2=0; org_id1=doc_org_id;
		 * org_id2=line_org_id; int parentOrgId1=0,parentOrgId2=0; //System.out.println(
		 * "*************************************************************************************************************Intercom:"
		 * +map);
		 * 
		 * int count=0; MOrgInfo orgInfo1=MOrgInfo.get(m_doc.getCtx(), org_id1);
		 * parentOrgId1=orgInfo1.getParent_Org_ID();
		 * 
		 * MOrgInfo orgInfo2=MOrgInfo.get(m_doc.getCtx(), org_id2);
		 * parentOrgId2=orgInfo2.getParent_Org_ID();
		 * 
		 * //System.out.println("parentOrgId1:"+parentOrgId1+"parentOrgId2:"+
		 * parentOrgId2+"org_id1:"+org_id1+"org_id1=2"+org_id2);
		 * 
		 * //if((parentOrgId1 !=0 && parentOrgId2!=0)&&(parentOrgId1==parentOrgId2))^M
		 * if(parentOrgId1==parentOrgId2) { //15 July 10 blocked if(parentOrgId1 !=0 &&
		 * parentOrgId2!=0) { retValue =false; } } else { if(parentOrgId1==0) {
		 * if(parentOrgId2==org_id1) { retValue =false; } } else {
		 * if(parentOrgId1==org_id2) { retValue =false; } }
		 * 
		 * if(parentOrgId2==0) { if(parentOrgId1==org_id2) { retValue =false; } } else {
		 * if(parentOrgId2==org_id1) { retValue =false; } } }
		 */
		/*
		 * Masud @ Sysnova Date: 9 Jan 2012 Only Trx between GojariaFeedSales and (KGPL
		 * and child of KGPL) In that case trx will be Intra
		 */
		/*
		 * if(parentOrgId1 == 1000049 && parentOrgId2 == 1000007) retValue = false; else
		 * if ((parentOrgId1 == 1000007 && parentOrgId2 == 1000049)) retValue = false;
		 * else if (org_id1 == 1000007 && org_id2 == 1000093) retValue = false; else if
		 * (org_id2 == 1000007 && org_id1 == 1000093) retValue = false;
		 * 
		 * return retValue;
		 */
	} // calculateIntercompany // calculateIntercompany

	// ##################### End: T20 ####################
	
	//
}   //  Fact