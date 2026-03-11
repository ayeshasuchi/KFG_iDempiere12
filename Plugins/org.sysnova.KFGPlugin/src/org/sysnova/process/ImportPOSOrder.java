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
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.*;

import org.compiere.model.*;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.*;
//##################### Start: T20 ##################
/* blocked for unused packages
import org.python.core.exceptions; 
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
 * */

//##################### End: T20 ####################


/**
 *	Import Order from I_Order
 *
 * 	@author 	Jorg Janke
 * 	@version 	$Id: ImportOrder.java,v 1.2 2006/07/30 00:51:02 jjanke Exp $
 */
/*
 * This process only for Banani parloru
 * @AD_Org_ID = 1000005
 * 
 */
public class ImportPOSOrder extends SvrProcess
{
	/**	Client to be imported to		*/
	private int				m_AD_Client_ID = 1000001;
	/**	Organization to be imported to		*/
	private int				m_AD_Org_ID = 1000005;
	/**	Delete old Imported				*/
	private boolean			m_deleteOldImported = true;
	/**	Document Action					*/
	private String			m_docAction = MOrder.DOCACTION_Complete;
	private String			scoopqty = "0.08"; //80gm per scoop
	private int				m_Pricelist_ID = 0;
	private int				c_Charge_ID = 1000353;//Trade Disscount

	/** Effective						*/
	private Timestamp		m_DateValue = null;
	
	

	int M_Locator_ID=0;
	ArrayList data=new ArrayList();

	String isShort="";
	boolean isEntered=false; 
	String trxName="ImportPosOrder";
	Trx trx = null;
	Boolean isSave=true;
	String info="";
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("AD_Client_ID"))
				m_AD_Client_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DeleteOldImported"))
				m_deleteOldImported = "Y".equals(para[i].getParameter());
			else if (name.equals("M_PriceList_ID"))
				m_Pricelist_ID = ((BigDecimal)para[i].getParameter()).intValue();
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
		StringBuffer sql = null;
		int no = 0;
		String clientCheck = " AND AD_Org_ID = "+m_AD_Org_ID +" AND doctypename='POS Order' AND AD_Client_ID=" + m_AD_Client_ID;

		//	****	Prepare	****

		//	Delete Old Imported
		try
		{
		if (m_deleteOldImported)
		{
			sql = new StringBuffer ("DELETE I_Order "
				  + "WHERE I_IsImported='Y'").append (clientCheck);
			no = DB.executeUpdate(sql.toString(), get_TrxName());
			log.fine("Delete Old Impored =" + no);
		}
		
		sql = new StringBuffer ("DELETE I_Order "
				  + "WHERE priceactual=0.00").append (clientCheck);
			no = DB.executeUpdate(sql.toString(), get_TrxName());
			log.fine("Delete Old Impored =" + no);
			
		//	Set Client, Org, IsActive, Created/Updated
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET AD_Client_ID = COALESCE (AD_Client_ID,").append (m_AD_Client_ID).append ("),"
			  + " AD_Org_ID = COALESCE (AD_Org_ID,").append (m_AD_Org_ID).append ("),"
			  + " IsActive = COALESCE (IsActive, 'Y'),"
			  + " Created = COALESCE (Created, SysDate),"
			  + " CreatedBy = COALESCE (CreatedBy, 0),"
			  + " Updated = COALESCE (Updated, SysDate),"
			  + " UpdatedBy = COALESCE (UpdatedBy, 0),"
			  + " I_ErrorMsg = ' ',"
			  + " I_IsImported = 'N' "
			  + "WHERE (I_IsImported<>'Y' OR I_IsImported IS NULL) AND doctypename='POS Order' AND AD_Org_ID= "+m_AD_Org_ID);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.info ("Reset=" + no);

		sql = new StringBuffer ("UPDATE I_Order o "
			+ "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid Org, '"
			+ "WHERE (AD_Org_ID IS NULL OR AD_Org_ID=0"
			+ " OR EXISTS (SELECT * FROM AD_Org oo WHERE o.AD_Org_ID=oo.AD_Org_ID AND (oo.IsSummary='Y' OR oo.IsActive='N')))"
			+ " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid Org=" + no);

		//	Document Type - PO - SO
		sql = new StringBuffer ("UPDATE I_Order o "	//	PO Document Type Name
			  + "SET C_DocType_ID=(SELECT C_DocType_ID FROM C_DocType d WHERE d.Name=o.DocTypeName"
			  + " AND d.DocBaseType='POO' AND o.AD_Client_ID=d.AD_Client_ID) "
			  + "WHERE C_DocType_ID IS NULL AND IsSOTrx='N' AND DocTypeName IS NOT NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set PO DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "	//	SO Document Type Name
			  + "SET C_DocType_ID=(SELECT C_DocType_ID FROM C_DocType d WHERE d.Name=o.DocTypeName"
			  + " AND d.DocBaseType='SOO' AND o.AD_Client_ID=d.AD_Client_ID) "
			  + "WHERE C_DocType_ID IS NULL AND IsSOTrx='Y' AND DocTypeName IS NOT NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set SO DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_DocType_ID=(SELECT C_DocType_ID FROM C_DocType d WHERE d.Name=o.DocTypeName"
			  + " AND d.DocBaseType IN ('SOO','POO') AND o.AD_Client_ID=d.AD_Client_ID) "
			//+ "WHERE C_DocType_ID IS NULL AND IsSOTrx IS NULL AND DocTypeName IS NOT NULL AND I_IsImported<>'Y'").append (clientCheck);
			  + "WHERE C_DocType_ID IS NULL AND DocTypeName IS NOT NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order "	//	Error Invalid Doc Type Name
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid DocTypeName, ' "
			  + "WHERE C_DocType_ID IS NULL AND DocTypeName IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid DocTypeName=" + no);
		//	DocType Default
		sql = new StringBuffer ("UPDATE I_Order o "	//	Default PO
			  + "SET C_DocType_ID=(SELECT MAX(C_DocType_ID) FROM C_DocType d WHERE d.IsDefault='Y'"
			  + " AND d.DocBaseType='POO' AND o.AD_Client_ID=d.AD_Client_ID) "
			  + "WHERE C_DocType_ID IS NULL AND IsSOTrx='N' AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set PO Default DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "	//	Default SO
			  + "SET C_DocType_ID=(SELECT MAX(C_DocType_ID) FROM C_DocType d WHERE d.IsDefault='Y'"
			  + " AND d.DocBaseType='SOO' AND o.AD_Client_ID=d.AD_Client_ID) "
			  + "WHERE C_DocType_ID IS NULL AND IsSOTrx='Y' AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set SO Default DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_DocType_ID=(SELECT MAX(C_DocType_ID) FROM C_DocType d WHERE d.IsDefault='Y'"
			  + " AND d.DocBaseType IN('SOO','POO') AND o.AD_Client_ID=d.AD_Client_ID) "
			  + "WHERE C_DocType_ID IS NULL AND IsSOTrx IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Default DocType=" + no);
		sql = new StringBuffer ("UPDATE I_Order "	// No DocType
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No DocType, ' "
			  + "WHERE C_DocType_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("No DocType=" + no);

		//	Set IsSOTrx
		sql = new StringBuffer ("UPDATE I_Order o SET IsSOTrx='Y' "
			  + "WHERE EXISTS (SELECT * FROM C_DocType d WHERE o.C_DocType_ID=d.C_DocType_ID AND d.DocBaseType='SOO' AND o.AD_Client_ID=d.AD_Client_ID)"
			  + " AND C_DocType_ID IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set IsSOTrx=Y=" + no);
		sql = new StringBuffer ("UPDATE I_Order o SET IsSOTrx='N' "
			  + "WHERE EXISTS (SELECT * FROM C_DocType d WHERE o.C_DocType_ID=d.C_DocType_ID AND d.DocBaseType='POO' AND o.AD_Client_ID=d.AD_Client_ID)"
			  + " AND C_DocType_ID IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set IsSOTrx=N=" + no);

		//	Price List
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_PriceList_ID=(SELECT MAX(M_PriceList_ID) FROM M_PriceList p WHERE p.IsDefault='Y'"
			  + " AND p.C_Currency_ID=o.C_Currency_ID AND p.IsSOPriceList=o.IsSOTrx AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_PriceList_ID IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Default Currency PriceList=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_PriceList_ID=(SELECT MAX(M_PriceList_ID) FROM M_PriceList p WHERE p.IsDefault='Y'"
			  + " AND p.IsSOPriceList=o.IsSOTrx AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_PriceList_ID IS NULL AND C_Currency_ID IS NULL AND I_IsImported<>'Y' ").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Default PriceList=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_PriceList_ID=(SELECT MAX(M_PriceList_ID) FROM M_PriceList p "
			  + " WHERE p.C_Currency_ID=o.C_Currency_ID AND p.IsSOPriceList=o.IsSOTrx AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_PriceList_ID IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Currency PriceList=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_PriceList_ID=(SELECT MAX(M_PriceList_ID) FROM M_PriceList p "
			  + " WHERE p.IsSOPriceList=o.IsSOTrx AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_PriceList_ID IS NULL AND C_Currency_ID IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set PriceList=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No PriceList, ' "
			  + "WHERE M_PriceList_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning("No PriceList=" + no);

		//	Payment Term
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_PaymentTerm_ID=(SELECT C_PaymentTerm_ID FROM C_PaymentTerm p"
			  + " WHERE o.PaymentTermValue=p.Value AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE C_PaymentTerm_ID IS NULL AND PaymentTermValue IS NOT NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set PaymentTerm=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_PaymentTerm_ID=(SELECT MAX(C_PaymentTerm_ID) FROM C_PaymentTerm p"
			  + " WHERE p.IsDefault='Y' AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE C_PaymentTerm_ID IS NULL AND o.PaymentTermValue IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Default PaymentTerm=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No PaymentTerm, ' "
			  + "WHERE C_PaymentTerm_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("No PaymentTerm=" + no);

		//	Warehouse
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_Warehouse_ID=(SELECT MAX(M_Warehouse_ID) FROM M_Warehouse w"
			  + " WHERE o.AD_Client_ID=w.AD_Client_ID AND o.AD_Org_ID=w.AD_Org_ID) "
			  + "WHERE M_Warehouse_ID IS NULL AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());	//	Warehouse for Org
		if (no != 0)
			log.fine("Set Warehouse=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_Warehouse_ID=(SELECT M_Warehouse_ID FROM M_Warehouse w"
			  + " WHERE o.AD_Client_ID=w.AD_Client_ID) "
			  + "WHERE M_Warehouse_ID IS NULL"
			  + " AND EXISTS (SELECT AD_Client_ID FROM M_Warehouse w WHERE w.AD_Client_ID=o.AD_Client_ID GROUP BY AD_Client_ID HAVING COUNT(*)=1)"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.fine("Set Only Client Warehouse=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No Warehouse, ' "
			  + "WHERE M_Warehouse_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("No Warehouse=" + no);

		//	BP from EMail
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET (C_BPartner_ID,AD_User_ID)=(SELECT C_BPartner_ID,AD_User_ID FROM AD_User u"
			  + " WHERE o.EMail=u.EMail AND o.AD_Client_ID=u.AD_Client_ID AND u.C_BPartner_ID IS NOT NULL) "
			  + "WHERE C_BPartner_ID IS NULL AND EMail IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set BP from EMail=" + no);
		//	BP from ContactName
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET (C_BPartner_ID,AD_User_ID)=(SELECT C_BPartner_ID,AD_User_ID FROM AD_User u"
			  + " WHERE o.ContactName=u.Name AND o.AD_Client_ID=u.AD_Client_ID AND u.C_BPartner_ID IS NOT NULL) "
			  + "WHERE C_BPartner_ID IS NULL AND ContactName IS NOT NULL"
			  + " AND EXISTS (SELECT Name FROM AD_User u WHERE o.ContactName=u.Name AND o.AD_Client_ID=u.AD_Client_ID AND u.C_BPartner_ID IS NOT NULL GROUP BY Name HAVING COUNT(*)=1)"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set BP from ContactName=" + no);
		//	BP from Value
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_BPartner_ID=(SELECT MAX(C_BPartner_ID) FROM C_BPartner bp"
			  + " WHERE o.BPartnerValue=bp.Value AND o.AD_Client_ID=bp.AD_Client_ID) "
			  + "WHERE C_BPartner_ID IS NULL AND BPartnerValue IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set BP from Value=" + no);
		//	Default BP
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_BPartner_ID=(SELECT C_BPartnerCashTrx_ID FROM AD_ClientInfo c"
			  + " WHERE o.AD_Client_ID=c.AD_Client_ID) "
			  + "WHERE C_BPartner_ID IS NULL AND BPartnerValue IS NULL AND Name IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Default BP=" + no);

		//	Existing Location ? Exact Match
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET (BillTo_ID,C_BPartner_Location_ID)=(SELECT C_BPartner_Location_ID,C_BPartner_Location_ID"
			  + " FROM C_BPartner_Location bpl INNER JOIN C_Location l ON (bpl.C_Location_ID=l.C_Location_ID)"
			  + " WHERE o.C_BPartner_ID=bpl.C_BPartner_ID AND bpl.AD_Client_ID=o.AD_Client_ID"
			  + " AND DUMP(o.Address1)=DUMP(l.Address1) AND DUMP(o.Address2)=DUMP(l.Address2)"
			  + " AND DUMP(o.City)=DUMP(l.City) AND DUMP(o.Postal)=DUMP(l.Postal)"
			  + " AND o.C_Region_ID=l.C_Region_ID AND o.C_Country_ID=l.C_Country_ID) "
			  + "WHERE C_BPartner_ID IS NOT NULL AND C_BPartner_Location_ID IS NULL"
			  + " AND I_IsImported='N'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Found Location=" + no);
		//	Set Bill Location from BPartner
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET BillTo_ID=(SELECT MAX(C_BPartner_Location_ID) FROM C_BPartner_Location l"
			  + " WHERE l.C_BPartner_ID=o.C_BPartner_ID AND o.AD_Client_ID=l.AD_Client_ID"
			  + " AND ((l.IsBillTo='Y' AND o.IsSOTrx='Y') OR (l.IsPayFrom='Y' AND o.IsSOTrx='N'))"
			  + ") "
			  + "WHERE C_BPartner_ID IS NOT NULL AND BillTo_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set BP BillTo from BP=" + no);
		//	Set Location from BPartner
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_BPartner_Location_ID=(SELECT MAX(C_BPartner_Location_ID) FROM C_BPartner_Location l"
			  + " WHERE l.C_BPartner_ID=o.C_BPartner_ID AND o.AD_Client_ID=l.AD_Client_ID"
			  + " AND ((l.IsShipTo='Y' AND o.IsSOTrx='Y') OR o.IsSOTrx='N')"
			  + ") "
			  + "WHERE C_BPartner_ID IS NOT NULL AND C_BPartner_Location_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set BP Location from BP=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No BP Location, ' "
			  + "WHERE C_BPartner_ID IS NOT NULL AND (BillTo_ID IS NULL OR C_BPartner_Location_ID IS NULL)"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("No BP Location=" + no);

		//	Set Country
		/**
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET CountryCode=(SELECT MAX(CountryCode) FROM C_Country c WHERE c.IsDefault='Y'"
			  + " AND c.AD_Client_ID IN (0, o.AD_Client_ID)) "
			  + "WHERE C_BPartner_ID IS NULL AND CountryCode IS NULL AND C_Country_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Country Default=" + no);
		**/
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_Country_ID=(SELECT C_Country_ID FROM C_Country c"
			  + " WHERE o.CountryCode=c.CountryCode AND c.AD_Client_ID IN (0, o.AD_Client_ID)) "
			  + "WHERE C_BPartner_ID IS NULL AND C_Country_ID IS NULL AND CountryCode IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Country=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid Country, ' "
			  + "WHERE C_BPartner_ID IS NULL AND C_Country_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid Country=" + no);

		//	Set Region
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "Set RegionName=(SELECT MAX(Name) FROM C_Region r"
			  + " WHERE r.IsDefault='Y' AND r.C_Country_ID=o.C_Country_ID"
			  + " AND r.AD_Client_ID IN (0, o.AD_Client_ID)) "
			  + "WHERE C_BPartner_ID IS NULL AND C_Region_ID IS NULL AND RegionName IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Region Default=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "Set C_Region_ID=(SELECT C_Region_ID FROM C_Region r"
			  + " WHERE r.Name=o.RegionName AND r.C_Country_ID=o.C_Country_ID"
			  + " AND r.AD_Client_ID IN (0, o.AD_Client_ID)) "
			  + "WHERE C_BPartner_ID IS NULL AND C_Region_ID IS NULL AND RegionName IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Region=" + no);
		//
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid Region, ' "
			  + "WHERE C_BPartner_ID IS NULL AND C_Region_ID IS NULL "
			  + " AND EXISTS (SELECT * FROM C_Country c"
			  + " WHERE c.C_Country_ID=o.C_Country_ID AND c.HasRegion='Y')"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid Region=" + no);

		//	Product
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_Product_ID=(SELECT MAX(M_Product_ID) FROM M_Product p"
			  + " WHERE o.ProductValue=p.Value AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_Product_ID IS NULL AND ProductValue IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Product from Value=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_Product_ID=(SELECT MAX(M_Product_ID) FROM M_Product p"
			  + " WHERE o.UPC=p.UPC AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_Product_ID IS NULL AND UPC IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Product from UPC=" + no);
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET M_Product_ID=(SELECT MAX(M_Product_ID) FROM M_Product p"
			  + " WHERE o.SKU=p.SKU AND o.AD_Client_ID=p.AD_Client_ID) "
			  + "WHERE M_Product_ID IS NULL AND SKU IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Product fom SKU=" + no);
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid Product, ' "
			  + "WHERE M_Product_ID IS NULL AND (ProductValue IS NOT NULL OR UPC IS NOT NULL OR SKU IS NOT NULL)"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid Product=" + no);

		//	Tax
		sql = new StringBuffer ("UPDATE I_Order o "
			  + "SET C_Tax_ID=(SELECT MAX(C_Tax_ID) FROM C_Tax t"
			  + " WHERE o.TaxIndicator=t.TaxIndicator AND o.AD_Client_ID=t.AD_Client_ID) "
			  + "WHERE C_Tax_ID IS NULL AND TaxIndicator IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Set Tax=" + no);
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=Invalid Tax, ' "
			  + "WHERE C_Tax_ID IS NULL AND TaxIndicator IS NOT NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("Invalid Tax=" + no);

		commit();
		
		//	-- New BPartner ---------------------------------------------------

		//	Go through Order Records w/o C_BPartner_ID
		sql = new StringBuffer ("SELECT * FROM I_Order "
			  + "WHERE I_IsImported='N' AND C_BPartner_ID IS NULL").append (clientCheck);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement (sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				X_I_Order imp = new X_I_Order (getCtx (), rs, get_TrxName());
				if (imp.getBPartnerValue () == null)
				{
					if (imp.getEMail () != null)
						imp.setBPartnerValue (imp.getEMail ());
					else if (imp.getName () != null)
						imp.setBPartnerValue (imp.getName ());
					else
						continue;
				}
				if (imp.getName () == null)
				{
					if (imp.getContactName () != null)
						imp.setName (imp.getContactName ());
					else
						imp.setName (imp.getBPartnerValue ());
				}
				//	BPartner
				MBPartner bp = MBPartner.get (getCtx(), imp.getBPartnerValue());
				if (bp == null)
				{
					bp = new MBPartner (getCtx (), -1, get_TrxName());
					bp.setClientOrg (imp.getAD_Client_ID (), imp.getAD_Org_ID ());
					bp.setValue (imp.getBPartnerValue ());
					bp.setName (imp.getName ());
					if (!bp.save ())
						continue;
				}
				imp.setC_BPartner_ID (bp.getC_BPartner_ID ());
				
				//	BP Location
				MBPartnerLocation bpl = null; 
				MBPartnerLocation[] bpls = bp.getLocations(true);
				for (int i = 0; bpl == null && i < bpls.length; i++)
				{
					if (imp.getC_BPartner_Location_ID() == bpls[i].getC_BPartner_Location_ID())
						bpl = bpls[i];
					//	Same Location ID
					else if (imp.getC_Location_ID() == bpls[i].getC_Location_ID())
						bpl = bpls[i];
					//	Same Location Info
					else if (imp.getC_Location_ID() == 0)
					{
						MLocation loc = bpl.getLocation(false);
						if (loc.equals(imp.getC_Country_ID(), imp.getC_Region_ID(), 
								imp.getPostal(), "", imp.getCity(), 
								imp.getAddress1(), imp.getAddress2()))
							bpl = bpls[i];
					}
				}
				if (bpl == null)
				{
					//	New Location
					MLocation loc = new MLocation (getCtx (), 0, get_TrxName());
					loc.setAddress1 (imp.getAddress1 ());
					loc.setAddress2 (imp.getAddress2 ());
					loc.setCity (imp.getCity ());
					loc.setPostal (imp.getPostal ());
					if (imp.getC_Region_ID () != 0)
						loc.setC_Region_ID (imp.getC_Region_ID ());
					loc.setC_Country_ID (imp.getC_Country_ID ());
					if (!loc.save ())
						continue;
					//
					bpl = new MBPartnerLocation (bp);
					bpl.setC_Location_ID (imp.getC_Location_ID ());
					if (!bpl.save ())
						continue;
				}
				imp.setC_Location_ID (bpl.getC_Location_ID ());
				imp.setBillTo_ID (bpl.getC_BPartner_Location_ID ());
				imp.setC_BPartner_Location_ID (bpl.getC_BPartner_Location_ID ());
				
				//	User/Contact
				if (imp.getContactName () != null 
					|| imp.getEMail () != null 
					|| imp.getPhone () != null)
				{
					MUser[] users = bp.getContacts(true);
					MUser user = null;
					for (int i = 0; user == null && i < users.length;  i++)
					{
						String name = users[i].getName();
						if (name.equals(imp.getContactName()) 
							|| name.equals(imp.getName()))
						{
							user = users[i];
							imp.setAD_User_ID (user.getAD_User_ID ());
						}
					}
					if (user == null)
					{
						user = new MUser (bp);
						if (imp.getContactName () == null)
							user.setName (imp.getName ());
						else
							user.setName (imp.getContactName ());
						user.setEMail (imp.getEMail ());
						user.setPhone (imp.getPhone ());
						if (user.save ())
							imp.setAD_User_ID (user.getAD_User_ID ());
					}
				}
				imp.save ();
			}	//	for all new BPartners
			rs.close ();
			pstmt.close ();
			//
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, "BP - " + sql.toString(), e);
		}
		sql = new StringBuffer ("UPDATE I_Order "
			  + "SET I_IsImported='E', I_ErrorMsg=I_ErrorMsg||'ERR=No BPartner, ' "
			  + "WHERE C_BPartner_ID IS NULL"
			  + " AND I_IsImported<>'Y'").append (clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		if (no != 0)
			log.warning ("No BPartner=" + no);

		commit();
		
		
		//	-- New Orders -----------------------------------------------------
		
		

			//	Go through Order Records w/o
			sql = new StringBuffer ("SELECT I_Order_ID,documentNo,dateordered,m_warehouse_id FROM I_Order "  //26-04-14
				  + "WHERE I_IsImported<>'Y' AND IsActive='N'").append (clientCheck)
				.append(" ORDER BY I_Order_ID,dateordered,cast(documentNo as INT)");
			PreparedStatement pstmt = DB.prepareStatement (sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			try
			{

				while (rs.next ())
				{
					//X_I_Order imp = new X_I_Order (getCtx (), rs, get_TrxName());
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getString(3));
					line.add(rs.getInt(4));  //26-04-14
					data.add(line);
				}
				rs.close();
				pstmt.close();
			}
			catch (Exception e)
			{
				rs.close();
				pstmt.close();
				addLog ("no Data Insert"+ e.getMessage());
				DB.rollback(false, get_TrxName());
				return "@Error@";
			}
		
			if(data.size() != 0)
			{
				saveOrder();
			}
			else{
				
				isSave=false;
				addLog (" NO Order Found To Import.");	
			}
		
		}
		catch(Exception e)
		{
			return "@Error@";
		}
		return "";
		
	}	//	doIt

	public void getlocator(int wareHouseId)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(getCtx());
		sql = new StringBuffer("");
		M_Locator_ID=0;
		sql.append("SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  isactive='Y' and M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value"
				);

		//System.out.println("checkTotalQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					
					M_Locator_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	
/*
 * To create sales order
 */
	private void saveOrder(){
		
		int noInsert = 0;
		int noInsertLine = 0;
		int oldC_BPartner_ID = 0;
		int oldBillTo_ID = 0;
		int oldC_BPartner_Location_ID = 0;
		String oldDocumentNo = "";
		ArrayList orderline=new ArrayList();
		MOrder order = null;
		int lineNo = 0;
		int C_OrderLine_ID=0;
		C_OrderLine_ID=0;
		info="";
		int anoInsert = 0;
		int anoInsertLine = 0;
		int anoInsertProdLine = 0;
		Savepoint sp1 = null;
		
		for(int a=0; a< data.size() ; a++){
  			try
  			{
	  			X_I_Order imp=null;
				Vector plist11=(Vector)data.get(a);
				int I_Order_ID=(Integer)plist11.get(0);
				int warehouseID=(Integer)plist11.get(3); //26-04-14
				getlocator(warehouseID); //26-04-14
				String cmpDocumentNo=(String)plist11.get(1)+"/"+(String)plist11.get(2);
	  		
				if (cmpDocumentNo == null)
					cmpDocumentNo = "";
				if(!oldDocumentNo.equals(cmpDocumentNo)){
					isSave=true;
					noInsert=0;
					noInsertLine=0;
					/*trx=null;
					trx = Trx.get(Trx.createTrxName(trxName), true);
					System.out.println("ProductionForPOS.java=====trx.getTrxName()::"+trx.getTrxName());
					System.out.println("IsTransaction Active: "+trx.isActive());		      	
			      	trx.start();
					System.out.println("IsTransaction Active: "+trx.isActive());*/
					
					trx = null;
					sp1 = null;
					trx = Trx.get(Trx.createTrxName(trxName), true);
					trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
					trx.getConnection().setAutoCommit(false);
					sp1 = trx.setSavepoint("sp1");
					
				}
				if(trx.isActive())
				{
					set_TrxName1(trx.getTrxName());

					imp=new X_I_Order(getCtx(),I_Order_ID,get_TrxName1());
					if (!oldDocumentNo.equals(cmpDocumentNo))
					{	
						oldC_BPartner_ID = imp.getC_BPartner_ID();
						oldC_BPartner_Location_ID = imp.getC_BPartner_Location_ID();
						oldBillTo_ID = imp.getBillTo_ID();
						//oldDocumentNo = imp.getDocumentNo();
						oldDocumentNo=(String)plist11.get(1)+"/"+(String)plist11.get(2);
						if (oldDocumentNo == null)
							oldDocumentNo = "";
						//
						order = new MOrder (getCtx(), 0,get_TrxName1());
						order.setClientOrg (imp.getAD_Client_ID(), imp.getAD_Org_ID());
						order.setC_DocTypeTarget_ID(1000030);  // Standard Order
						order.setIsSOTrx(imp.isSOTrx());
						
						//	Ship Partner
						order.setC_BPartner_ID(imp.getC_BPartner_ID());
						order.setC_BPartner_Location_ID(imp.getC_BPartner_Location_ID());
						if (imp.getAD_User_ID() != 0)
							order.setAD_User_ID(imp.getAD_User_ID());
						//	Bill Partner
						order.setBill_BPartner_ID(imp.getC_BPartner_ID());
						order.setBill_Location_ID(imp.getBillTo_ID());
						//
						if (imp.getDescription() != null)
							order.setDescription(imp.getDescription());
						order.setC_PaymentTerm_ID(imp.getC_PaymentTerm_ID());
						int aa=imp.getM_PriceList_ID();
						order.setM_PriceList_ID(1000010);//Parlor PriceList
						order.setM_Warehouse_ID(imp.getM_Warehouse_ID());
						if (imp.getM_Shipper_ID() != 0)
							order.setM_Shipper_ID(imp.getM_Shipper_ID());
						order.setPaymentRule("B");//rifat added PAYMENTRULE_Cash
						
						if (imp.getAD_OrgTrx_ID() != 0)
							order.setAD_OrgTrx_ID(imp.getAD_OrgTrx_ID());
						//if (imp.getC_Activity_ID() != 0)
							order.setC_Activity_ID(1000002);//Marketing Overhead//imp.getC_Activity_ID());
						if (imp.getC_Campaign_ID() != 0)
							order.setC_Campaign_ID(imp.getC_Campaign_ID());
						if (imp.getC_Project_ID() != 0)
							order.setC_Project_ID(imp.getC_Project_ID());
						//
						if (imp.getDateOrdered() != null)
							order.setDateOrdered(imp.getDateOrdered());
						if (imp.getDateOrdered() != null)
							order.setDateAcct(imp.getDateOrdered());
						
						//order.save();
						if(!order.save())
						{
							info= info+" Order Not Save For DocumentNo :"+cmpDocumentNo+" " +Msg.translate(getCtx (),order.getProcessMsg());
							isSave=false;
						}
						
						if (imp.getDocumentNo() != null)
							order.setDocumentNo(order.getDocumentNo()+"|"+imp.getDocumentNo());
						//
						//order.save();
						if(order.save())
						{
							noInsert++;
							lineNo = 10;
						}
						else
						{
							info= info+" Order Not Save For DocumentNo :"+cmpDocumentNo+" " +Msg.translate(getCtx (),order.getProcessMsg());
							isSave=false;
						} 
					}
						
					if (imp.getM_Product_ID() != 0){
						//ok
					}
					else
					{
						if (imp.getPriceActual().compareTo(Env.ZERO) == -1){
							//ok
						}
						else{
							continue;
						}
					}
					imp.setC_Order_ID(order.getC_Order_ID());
					//	New OrderLine
					Vector<Object> order_line = new Vector<Object>();
					MOrderLine line = new MOrderLine (order);
					line.setLine(lineNo);
					lineNo += 10;
					if (imp.getM_Product_ID() != 0)
						line.setM_Product_ID(imp.getM_Product_ID(), true);
					else
					{
						if (imp.getPriceActual().compareTo(Env.ZERO) == -1){
							line.setC_Charge_ID(c_Charge_ID);
						}
						else{
							isSave=false;
							info= info+" No Product Or Charge found. Sales DocumentNO :"+cmpDocumentNo;
							//addLog("No Product Or Charge found. Sales DocumentNO:"+imp.getDocumentNo());
						}
					}
					line.setQty(imp.getQtyOrdered());
					line.setPrice();
					//if (imp.getPriceActual().compareTo(Env.ZERO) != 0)
					{
						line.setPrice(imp.getPriceActual());
					   // line.setPriceLimit(imp.getPriceActual());
					    line.setPriceList(imp.getPriceActual());
					}
					if (imp.getC_Tax_ID() != 0)
						line.setC_Tax_ID(imp.getC_Tax_ID());
					else
					{
						line.setTax();
						imp.setC_Tax_ID(line.getC_Tax_ID());
					}
					if (imp.getFreightAmt() != null)
						line.setFreightAmt(imp.getFreightAmt());
					if (imp.getLineDescription() != null)
						line.setDescription(imp.getLineDescription());
					if (imp.getDescription() != null)
						line.setDescription(imp.getDescription());
					line.save();
					if(line.save())
					{
						order_line.add(order.getC_Order_ID());
						order_line.add(line.getC_OrderLine_ID());
						order_line.add(imp.getM_Product_ID());
						order_line.add(imp.getQtyOrdered());
						order_line.add(imp.getPriceActual());	
						order_line.add(imp.getDescription());	//24-12-13				
						orderline.add(order_line);
					}
					else
					{
						isSave=false;
						info= info+" Sales OrderLine not save."+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
						//addLog ("Sales OrderLine not save."+imp.getDocumentNo()+  Msg.parseTranslation(getCtx (),order.getProcessMsg()));
					}
					imp.setC_OrderLine_ID(line.getC_OrderLine_ID());
					C_OrderLine_ID=line.getC_OrderLine_ID();
					imp.setI_IsImported(true);
					imp.setProcessed(true);
					if (imp.save())
					{
						noInsertLine++;
					}
					else
					{
						info= info+" Sales Order not save."+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
						//addLog ("Sales Order not save."+imp.getDocumentNo()+  Msg.parseTranslation(getCtx (),order.getProcessMsg()));
						isSave=false;						
					}
						
					//=============================
						
					String nextDocumentNo="";
					if(a != (data.size()-1)){
						Vector nextPlist=(Vector)data.get(a+1);
						nextDocumentNo=(String)nextPlist.get(1)+"/"+(String)nextPlist.get(2);
						String nextdate=(String) nextPlist.get(2);
						Timestamp nextdateordered=Timestamp.valueOf(nextdate);
						int nextI_Order_ID=(Integer)nextPlist.get(0);
				
					}
					if(nextDocumentNo != ""){
						if(!nextDocumentNo.equals(cmpDocumentNo)){
							if (order != null)
							{	
								if (m_docAction != null && m_docAction.length() > 0)
								{
									order.setDocAction(m_docAction);
									boolean iscomplete= order.processIt (m_docAction);
									if(iscomplete==true && order.save()){
										//order.save();
										String msg=save_Shipment(order,orderline,get_TrxName1());
										orderline.clear();
										if(msg == "")
										{
											
										}
										else
										{
											isSave=false;
											info= info+" "+msg+Msg.parseTranslation(getCtx (),order.getProcessMsg());
										}
									}
									else{
										info= info+" Sales Order Not Completed For "+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
										isSave=false;
									}
								}
								//order.save();
								if(!order.save())
								{
									info= info+" Could not be saved in Sales Order For "+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
									isSave=false;
								
								}	
								if(isSave !=false){
									try{
										//trx.commit();
										trx.getConnection().commit();
										trx.close();
										trx=null;
										anoInsert=anoInsert+noInsert;
										anoInsertLine=anoInsertLine+noInsertLine;
									}
									catch(Exception e){
										try{
											//trx.rollback();
											trx.getConnection().rollback(sp1);
										}	
										catch(Exception e1)
										{
											System.out.println("trx Rollback Excep"+e1.getMessage());
										}
										trx.close();
										trx=null;
										info=info+"<br> Transaction Rolled Back For"+oldDocumentNo+" "+e.getMessage();	
										
										System.out.println("trx not commit Excep"+e.getMessage());
										//info=info+" Transaction not commit For"+oldDocumentNo;	
									}
								}
								else{
									try{
										//trx.rollback();
										trx.getConnection().rollback(sp1);

									}	
									catch(Exception e1)
									{
										System.out.println("trx Rollback Excep"+e1.getMessage());
									}
									trx.close();
									trx=null;
									info=info+" Transaction Rolled Back For"+oldDocumentNo;	
								}	
							}	
						}
					}
					else{
						if (order != null)
						{	
							if (m_docAction != null && m_docAction.length() > 0)
							{
								order.setDocAction(m_docAction);
								boolean iscomplete= order.processIt (m_docAction);
								if(iscomplete==true){
									order.save();
									String msg=save_Shipment(order,orderline,get_TrxName1());
									orderline.clear();
									if(msg == "")
									{
										
									}
									else
									{
										isSave=false;
										info= info+" "+msg+Msg.parseTranslation(getCtx (),order.getProcessMsg());
									}
								}
								else{
									info= info+" Sales Order Not Completed For "+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
									isSave=false;
								}
							}
							order.save();
							if(!order.save())
							{
								info= info+" Could not be saved in Sales Order For "+cmpDocumentNo+  Msg.parseTranslation(getCtx (),order.getProcessMsg());
								isSave=false;
							
							}	
							if(isSave !=false){
								try{
									//trx.commit();
									trx.getConnection().commit();
									trx.close();
									trx=null;
									anoInsert=anoInsert+noInsert;
									anoInsertLine=anoInsertLine+noInsertLine;
								}
								catch(Exception e){
									System.out.println("trx not commit Excep"+e.getMessage());
									info=info+" Transaction not commit For"+oldDocumentNo;	
									trx.close();
									trx=null;
								}
							}
							else{
								try{
									//trx.rollback();
									trx.getConnection().rollback(sp1);
									trx.close();
									trx=null;
								}	
								catch(Exception e1)
								{

									try{
										//trx.rollback();
										trx.getConnection().rollback(sp1);

									}	
									catch(Exception e11)
									{
										System.out.println("trx Rollback Excep"+e11.getMessage());
									}
									trx.close();
									trx=null;
									info=info+"<br> Transaction Rolled Back For"+oldDocumentNo+" "+e1.getMessage();	
									
									System.out.println("trx not commit Excep"+e1.getMessage());
									//info=info+" Transaction not commit For"+oldDocumentNo;	
								
									System.out.println("trx Rollback Excep"+e1.getMessage());
								}
								info=info+" Transaction Rolled Back For"+oldDocumentNo;	
							}	
						}
					}
			}
			//	New Order
  					
  		}
  		catch(Exception e)
		{
			isSave=false;	
			try
			{
				//trx.rollback();
				trx.getConnection().rollback(sp1);
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			trx.close();
			trx=null;
			info=info+"<br> Transaction Rolled Back For"+e;
			System.out.println(e.getMessage());
		}
	}
		
		addLog (0, null, new BigDecimal (anoInsert), "@C_Order_ID@: @Inserted@");
		addLog (0, null, new BigDecimal (anoInsertLine), "@C_OrderLine_ID@: @Inserted@");
		addLog (0, null, new BigDecimal (0), info);
		  
	}
	
	//For completing the shipment,invoice and cash 
	
	private String save_Shipment (MOrder order,ArrayList orderline,String trxName) 
	{	
		
		String msg="";
		MInOut mInout=null;
		int minoutId=0;
		int minvoiceId=0;
		
		mInout=new MInOut(getCtx(), 0,trxName);	
		mInout.setIsSOTrx(true);
		mInout.setDescription(order.getDescription());
		MBPartner bp = new MBPartner(getCtx(), order.getC_BPartner_ID(), trxName);
		mInout.setBPartner(bp);
		//mInout.setDocAction(mInout.DOCACTION_Complete);
		mInout.setIsApproved(true);
		//mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
		mInout.setC_Order_ID(order.getC_Order_ID());
		mInout.setSendEMail(false);
		
		mInout.setAD_Org_ID(order.getAD_Org_ID());
		mInout.setM_Warehouse_ID(order.getM_Warehouse_ID());
		mInout.setDateAcct(order.getDateAcct());
		mInout.setMovementDate(order.getDateAcct());
		mInout.setMovementType("C-");
		mInout.setC_DocType_ID(1000011);//3.5+3.6 same MMShipment
		mInout.setDeliveryRule("A");
		mInout.setDeliveryViaRule("P");
		//mInout.setDocStatus("CO");
		mInout.setFreightCostRule("I");
		mInout.setIsInDispute(false);
		mInout.setIsInTransit(false);
		mInout.setIsPrinted(false);
		mInout.setPriorityRule("5");
		mInout.setProcessed(false);
		mInout.setC_Activity_ID(1000002);//Marketing Overhead
		boolean isSaveSO=mInout.save();
		if(isSaveSO)
		{
			minoutId=mInout.get_ID();
		}
		else
		{
			isSave=false;
			msg="Shipment Not Saved. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			
		}
	
		//System.out.println("mSalesOrderId::"+minoutId);
		int LineNo=10;
		int createdLine=0;
		BigDecimal lineNetAmt=Env.ZERO;
		if(minoutId >0 && (isSave != false))
		{	
			for(int i=0;i < orderline.size();i++)
			{
				Vector shipmentlineProductLine=(Vector)orderline.get(i);
				int c_order_id=(Integer)shipmentlineProductLine.get(0);
				int c_orderline_id=(Integer)shipmentlineProductLine.get(1);
				int product_id=(Integer)shipmentlineProductLine.get(2);
				BigDecimal qty=(BigDecimal)shipmentlineProductLine.get(3);
				BigDecimal price=(BigDecimal)shipmentlineProductLine.get(4);
				String desc=(String)shipmentlineProductLine.get(5); //24-12-13
	
				MInOutLine mInoutLine=null;
				boolean isSave_mInoutLineLine=false;
				mInoutLine=new MInOutLine(mInout);
				mInoutLine.setC_OrderLine_ID(c_orderline_id);
				mInoutLine.setAD_Org_ID(order.getAD_Org_ID());
				//mInoutLine.setM_Product_ID(product_id);
	
				if (price.compareTo(Env.ZERO) == -1){
					mInoutLine.setC_Charge_ID(c_Charge_ID);
				}
				else{
					
					mInoutLine.setM_Product_ID(product_id);
				}
				mInoutLine.setDescription(desc); //24-12-13
				mInoutLine.setM_AttributeSetInstance_ID(0);
				mInoutLine.setQtyEntered(qty);
				mInoutLine.setMovementQty(qty);
				mInoutLine.setLine(LineNo);
				//mInoutLine.setC_UOM_ID(1000000);
				mInoutLine.setIsInvoiced(false);
				mInoutLine.setIsDescription(false);
				mInoutLine.setM_Locator_ID(M_Locator_ID);
				mInoutLine.setProcessed(false);
				isSave_mInoutLineLine=mInoutLine.save();
				
				if(!isSave_mInoutLineLine)
				{
					isSave=false;
					msg="Shipment Line Not Saved . DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
				
				}
				else
				{
					LineNo +=10;
					createdLine +=1;
				}
				
			}
		}
		
		if(minoutId >0&&(isSave !=false))
		{
			mInout.setDocAction(mInout.DOCACTION_Complete);
			boolean isProcessed=mInout.processIt(mInout.DOCACTION_Complete);;
			if(isProcessed != false){
				if(!mInout.save())
				{	
					isSave=false;
					msg="Shipment Not Saved . DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();		
				}
			}	
			else
			{
				isSave=false;
				msg="Shipment Not completed . DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			}
		}
		
		if(minoutId >0 && isSave != false){
						
			MInOut ship = new MInOut (getCtx(), minoutId, trxName);
			if (ship.get_ID() == 0){
				isSave=false;
				info=info+"Shipment not found. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			}
			if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			{
				isSave=false;
				msg="MInOut Not Saved & Not Completed. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			}
			
			MInvoice invoice = new MInvoice (ship, null);
			invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
			invoice.setDocAction(invoice.DOCACTION_Complete);
			invoice.setM_PriceList_ID(order.getM_PriceList_ID());
			invoice.setDateAcct(order.getDateAcct());
			invoice.setDateInvoiced(order.getDateOrdered());
			invoice.setC_Activity_ID(1000002);//Marketing Overhead
		
			if (!invoice.save())
			{
				isSave=false;
				msg="Cannot save Invoice. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			}
			MInOutLine[] shipLines = ship.getLines(false);
			for (int i = 0; i < shipLines.length && (isSave !=false); i++)
			{
				MInOutLine sLine = shipLines[i];
				MInvoiceLine line = new MInvoiceLine(invoice);
				line.setShipLine(sLine);
				line.setDescription(sLine.getDescription()); //24-12-13
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				if (!line.save()){
					isSave=false;
					msg=info+"Cannot save Invoice Line. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
				}
				
			}
			String inv="";
			boolean isProcessed=false;
			//invoice.save();
			if(isSave !=false){
				invoice.setDocAction(invoice.DOCACTION_Complete);
				isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			}
			if(isProcessed && (isSave !=false)){
				invoice.setDocStatus("CO");
				boolean isInvSave=invoice.save();
				if(isInvSave != false)
					minvoiceId=invoice.get_ID();
				else
				{
					isSave=false;
					msg="Invoice not saved. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
				}						
			}
			else{
				isSave=false;
				msg="Invoice can not be completed. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
			}
		}

		if(minvoiceId > 0 && isSave != false){
		{
			int cash_ID=0;
			int cashline_ID=0;
			{
				StringBuffer fsql = new StringBuffer("");
				
				ResultSet rs1=null;
				PreparedStatement pstmt1=null;
				fsql = new StringBuffer("");
				Timestamp date1=null;
				fsql.append("select c.C_cash_ID from C_cash c" +
						" join C_cashline cl on (c.C_cash_ID=cl.C_cash_ID)" +
						" join C_Invoice cin on (cin.C_Invoice_ID=cl.C_Invoice_ID)" +
						" where cin.C_Invoice_ID="+minvoiceId);
				try
					{
						pstmt1 = DB.prepareStatement(fsql.toString(), trxName);
						rs1 = pstmt1.executeQuery();
						while (rs1.next())
						{
							cash_ID=rs1.getInt(1);							
						}
						rs1.close();
						pstmt1.close();
				}
				catch (SQLException e)
				{
					isSave=false;
					msg="Cash not Found";
				}
				MCash cash=new MCash(getCtx(), cash_ID, trxName);
				cash.setDocAction(cash.DOCACTION_Complete);
				boolean isok=cash.processIt (cash.DOCACTION_Complete);
				if(!isok){
					isSave=false;
					msg="Cash can not be completed. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
				}
				else{
					if(!cash.save()){
						isSave=false;
						msg="Cash can not be completed. DocumentNo : "+order.getDocumentNo()+" DateOrdered : "+order.getDateOrdered();
					}
				}
			}
		}
	}
	return msg;
	
	
	}
	
	private String m_trxName1 = null;
	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
	public void set_TrxName1(String trxName) {
		m_trxName1 = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName1() {
		return m_trxName1;
	} // getTrx
	

}	//	ImportOrder