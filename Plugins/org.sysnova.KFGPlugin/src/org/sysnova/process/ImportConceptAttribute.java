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
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.logging.Level;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.eevolution.model.X_HR_Attribute;
import org.eevolution.model.X_HR_Employee;

/**
 *	Update / Create concept wise employee Attribute
 * 	@author 	shyamal@sysnova.com on 14/11/2019
 * 	@version 1.1	
 */
public class ImportConceptAttribute extends SvrProcess
{
	private int	 m_AD_Org_ID = 0;
	private int  m_C_BPartner_ID=0;
	private Timestamp	m_DateValue = null;
	private String conceptID=null;
	private ArrayList notExistEmpList=new ArrayList();
	private ArrayList inactiveEmpList=new ArrayList();
	
	protected void prepare()
	{
		if (m_DateValue == null)
			m_DateValue = new Timestamp (System.currentTimeMillis());
	    // subtract 12 months
		Calendar cal = Calendar.getInstance();
	    cal.setTimeInMillis(m_DateValue.getTime());
	    cal.add(Calendar.MONTH, -24);
	    m_DateValue = new Timestamp(cal.getTime().getTime());
	    System.out.println(m_DateValue);
	}	//	prepare


	protected String doIt() throws java.lang.Exception
	{
		PreparedStatement pstmt=null;
		ResultSet rs=null;
		StringBuffer sql = null;
		int no = 0;
		int updatecnt=0;
		sql = new StringBuffer ("SELECT conceptvalue,value,amount FROM I_ConceptAttribute WHERE conceptvalue in('2003','2004','2006','2008','2018','2025','2036','2037','2038','2021','2041','2043','2044') and I_IsImported='N' AND Processed='N'"); //2021 by ayesha @25jul2023 //2043 @10jul2024
		try
		{
			pstmt = DB.prepareStatement (sql.toString(), get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				conceptID=rs.getString(1);
				String empID=rs.getString(2);
				BigDecimal amt=rs.getBigDecimal(3);
				
				getEmployeeInfo(empID);
				if(m_C_BPartner_ID==0) continue;
				updateEmployeeAttribute(m_C_BPartner_ID, conceptID, amt);
				updatecnt++;
			}
			sql = new StringBuffer ("UPDATE I_ConceptAttribute SET I_IsImported='Y', Processed='Y' WHERE I_IsImported='N' and Processed='N' and conceptvalue='"+conceptID+"'");
			no = DB.executeUpdate(sql.toString(), get_TrxName());
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, "CreateBP", e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs=null;pstmt=null;
		}
		String totalemp="Total Emp:"+ no;
		String updatemsg=", Updated:"+ updatecnt;
		String wrongEmpList="";
		String inactiveEmp="";
		String msg="";
		msg=totalemp.concat(updatemsg);
		if(notExistEmpList.size()>0)
		{
			wrongEmpList=", Wrong EmpID:"+notExistEmpList;
			msg=msg.concat(""+wrongEmpList);
		}
		if(inactiveEmpList.size()>0)
		{
			inactiveEmp=", Inactive EmpID:"+inactiveEmpList;
			msg=msg.concat(""+inactiveEmp);
		}
		addLog (msg);
		notExistEmpList.clear();
		inactiveEmpList.clear();
		return "";
	}	//	doIt
	
	public void getEmployeeInfo(String empID)
	{
		m_AD_Org_ID=0;
		m_C_BPartner_ID=0;
		
		String sqlinactiveEmp="select HR_Employee_ID from hr_Employee where isactive='N' and value='"+empID+"'";
		int inActive_HR_Employee_ID=DB.getSQLValue(get_TrxName(), sqlinactiveEmp);
		if(inActive_HR_Employee_ID<0) inActive_HR_Employee_ID=0;
		
		String sql="select HR_Employee_ID from hr_Employee where isactive='Y' and value='"+empID+"'";
		int HR_Employee_ID=DB.getSQLValue(get_TrxName(), sql);
		if(HR_Employee_ID<0) HR_Employee_ID=0;
		if(HR_Employee_ID>0)
		{
			X_HR_Employee emp = new  X_HR_Employee(getCtx(), HR_Employee_ID, get_TrxName());
			m_AD_Org_ID=emp.getAD_Org_ID();
			m_C_BPartner_ID=emp.getC_BPartner_ID();
		}
		
		if(HR_Employee_ID==0 && inActive_HR_Employee_ID==0)
		{
			notExistEmpList.add(empID);
			notExistEmpList.toString();
		}
		
		
		if(inActive_HR_Employee_ID>0)
		{
			inactiveEmpList.add(empID);
			inactiveEmpList.toString();
		}
	}

	public void updateEmployeeAttribute(int bpartner_id, String concept_id, BigDecimal amt)
	{
		String sqlConceptID="select distinct hr_concept_id from hr_concept where value='"+concept_id+"'";
		int hr_concept_id=DB.getSQLValue(get_TrxName(), sqlConceptID);
		
		String sql="select distinct hr_attribute_id from hr_attribute where c_bpartner_id="+bpartner_id+" and hr_concept_id="+hr_concept_id+"";
		int hr_attribute_id=DB.getSQLValue(get_TrxName(), sql);
		if(hr_attribute_id<0) hr_attribute_id=0;
		
		X_HR_Attribute att = new  X_HR_Attribute(getCtx(), hr_attribute_id, get_TrxName());
		
		if(hr_attribute_id>0)
		{
			att.setAmount(amt);
		}
		else
		{
			att.setAD_Org_ID(m_AD_Org_ID);
			att.setHR_Concept_ID(hr_concept_id);
			att.setC_BPartner_ID(bpartner_id);
			att.setValidFrom(m_DateValue);
			att.setColumnType("A");
			att.setAmount(amt);
		}
		att.save();
	}
}
