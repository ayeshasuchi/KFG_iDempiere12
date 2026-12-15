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

package org.sysnova.webui.apps.form;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Properties;
import java.util.logging.Level;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.compiere.model.MOrg;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.Analysis;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.A;
import org.zkoss.zul.Groupbox;

public class WVehicleBooking extends Analysis implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WVehicleBooking.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = "WVehicleBooking"; // 18 Nov 09

	private String info = "";
	Panel parameterPanel = new Panel();
	int AD_Client_ID = 0;
	int AD_User_ID = 0;
	// ///////////////////////////////////////////////////////////

	public WVehicleBooking() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();
			//
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Dispose
	 */
	public void dispose() {

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		Label t = new Label("Link");
		row1.appendCellChild(t, 1);

		MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);
		String empName = "";
		String empDesig = "";
		String empDept = "";
		String empOrg = "";
		String empID = "";
		String empEmail = "";
		//
		/*
		 * String sql = "" +
		 * "Select emp.value,emp.name, job.name as desig, dept.name as dept" +
		 * " , (Select name from ad_org where ad_org_id=emp.ad_org_id) org" +
		 * " , emp.email " + " from 	hr_employee emp  " +
		 * " join hr_job as job on (emp.hr_job_id = job.hr_job_id) " +
		 * " join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
		 * + " where emp.isactive ='Y' and emp.ad_client_id = " + AD_Client_ID +
		 * " and emp.C_BPartner_ID=" + usr.getC_BPartner_ID()
		 */
		
		String sql = "WITH RECURSIVE emp_data AS ("
		        + " SELECT emp.value, emp.name, emp.hr_job_id, emp.hr_department_id, emp.ad_org_id, emp.email"
		        + " FROM hr_employee emp"
		        + " WHERE emp.isactive = 'Y'"
		        + " AND emp.ad_client_id = " + AD_Client_ID
		        + " AND emp.c_bpartner_id = " + usr.getC_BPartner_ID()
		        + "), dept_tree AS ("
		        + " SELECT d.hr_department_id, d.hr_department_parent_id, d.name, d.name::text AS dept_path"
		        + " FROM hr_department d"
		        + " JOIN emp_data e ON e.hr_department_id = d.hr_department_id"
		        + " UNION ALL"
		        + " SELECT p.hr_department_id, p.hr_department_parent_id, p.name,"
		        + " p.name || ' / ' || dt.dept_path"
		        + " FROM hr_department p"
		        + " JOIN dept_tree dt ON p.hr_department_id = dt.hr_department_parent_id"
		        + ")"
		        + " SELECT e.value, e.name, job.name AS desig,"
		        + " MAX(CASE WHEN dt.hr_department_parent_id IS NULL THEN dt.dept_path END) AS dept,"
		        + " (SELECT name FROM ad_org WHERE ad_org_id = e.ad_org_id) AS org,"
		        + " e.email"
		        + " FROM emp_data e"
		        + " JOIN hr_job job ON e.hr_job_id = job.hr_job_id"
		        + " JOIN dept_tree dt ON 1 = 1"
		        + " GROUP BY e.value, e.name, job.name, e.ad_org_id, e.email";
				;
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				empName = rs.getString(2);
				empDesig = rs.getString(3);
				empDept = rs.getString(4);
				empOrg = rs.getString(5);
				empID = rs.getString(1);
				empEmail = rs.getString(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		
		if(empID == null || empID.equals("null") || empID.length() <= 0) {
			t = new Label("No Employee ID found");
			row1.appendCellChild(t, 1);
			return;
		}
		
		//
		String mapLink = "";
		//
		String json = "{" 
						+ "\"empID\":\"" + empID + "\"," 
						+ "\"empName\":\"" + empName + "\"," 
						+ "\"empDesig\":\"" + empDesig + "\","
						+ "\"empDept\":\"" + empDept + "\"," 
 						+ "\"empOrg\":\"" + empOrg  + "\"," 
						+ "\"empEmail\":\"" + empEmail + "\"" 
 					+ "}";

		String encodedJson = "";
		try {
			encodedJson = URLEncoder.encode(json, "UTF-8");
		} catch (UnsupportedEncodingException e) {
 			e.printStackTrace();
		}

		String encryptedJson = encrypt(encodedJson);
 		//mapLink = "http://172.16.9.132:3000/requisition?json=" + encryptedJson ; //Mehvish Rahman Ukasha Server;
 		mapLink = "http://172.16.253.204:3000/requisition?json=" + encryptedJson;//Live server
		System.out.println("Encoded URL:\n" + mapLink);

		A link = new A("Click for Vehicle Booking" );
		link.setHref(mapLink);
		link.setTarget("_blank"); // Open in new tab
		link.setStyle("color: blue; text-decoration: underline; text-align:center");
		row1.appendCellChild(link, 2);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	//
	private static final String SECRET_KEY = "1234567890123456"; // 16 chars (AES-128)
    private static final String INIT_VECTOR = "abcdefghijklmnop"; // 16 chars IV

	public static String encrypt(String value) {
        try {
            IvParameterSpec iv = new IvParameterSpec(INIT_VECTOR.getBytes("UTF-8"));
            SecretKeySpec skeySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);

            byte[] encrypted = cipher.doFinal(value.getBytes());
            return Base64.getUrlEncoder().encodeToString(encrypted);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static String decrypt(String encrypted) {
        try {
            IvParameterSpec iv = new IvParameterSpec(INIT_VECTOR.getBytes("UTF-8"));
            SecretKeySpec skeySpec = new SecretKeySpec(SECRET_KEY.getBytes("UTF-8"), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);

            byte[] original = cipher.doFinal(Base64.getUrlDecoder().decode(encrypted));
            return new String(original);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }
    //
    
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {

		}
	} // actionPerformed

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	@Override
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub

	}
}