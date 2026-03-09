/******************************************************************************
 * Product: iDempiere - sub-project of ADempiere 				              *
 * Copyright (C) ALL GPL FOSS PROJECTS where taken				              *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/

package org.compiere.process;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.logging.Level;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.activemq.transport.stomp.Stomp.Headers.Subscribe;
import org.apache.activemq.transport.stomp.StompConnection;
import org.apache.activemq.transport.stomp.StompFrame;
import org.compiere.Adempiere;
import org.compiere.model.MBPartner;
import org.compiere.model.X_I_Order;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.Env;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
public class ImportQueue2AD extends SvrProcess{
	private static int cnt = 0;	
	private static String p_Test = "N";
	private static String p_Link = "/queue/Orders";
	private static String p_LinkURL = "localhost";

	/**
	 * Called from Process in POS Synchronisation menu.
	 * @author Based on ActiveMQ and XML foss resource. Redhuan D. Oon http://www.red1.org/adempiere
	 * @param set from Process params in prepare()
	 * @throws Exception for ActiveMQ Stomp connection
	 * Importing of Orders from POS into I_Orders. Then separately from same menu
	 *  process the I_Orders into Sales Orders
	 */ 

	public static void main(String[] args) throws Exception {
//		parseXMLString(""); //uncomment for testing purpose. break and abort at next line
		while(true)
			{
			StompConnection connection = new StompConnection();
			connection.open("localhost",61613); //to reference openbravo.properties in ExternalSalesHelper class
			connection.connect("","");
			connection.subscribe(p_Link, Subscribe.AckModeValues.CLIENT);
			connection.begin("MQOrders");
			StompFrame message = null;
			
			try
			{
				message=connection.receive();
			}
			catch (Throwable e){
				connection.disconnect();
				return ;
			}
			System.out.println(message.getBody());
			
			if	(parseXMLString(message.getBody()))
				System.out.println("SUCCESS: Records equal to I_Orders");	
			
			else
				System.out.println("ERROR: Records NOT equal to I_Orders");
			
			if (p_Test.equals("N")) //not to acknowledge but to allow for repeat read
				connection.ack(message, "MQOrders");
				
			connection.commit("MQOrders");
			connection.disconnect();
			}

		}
	
	private static boolean parseXMLString(String message) throws  SAXException, ParserConfigurationException, IOException {
//uncomment for testing, together with above
//		message = "<?xml version=\"1.0\"?><entityDetail><type>I_Order</type><BPartnerValue>Joe Block</BPartnerValue><detail><DocTypeName>POS Order</DocTypeName><AD_Client_ID>11</AD_Client_ID><AD_Org_ID>11</AD_Org_ID><DocumentNo>40</DocumentNo><DateOrdered>2011-09-08 14:52:52.152</DateOrdered><ProductValue>Rake-Metal</ProductValue><QtyOrdered>1.0</QtyOrdered><PriceActual>12.0</PriceActual><TaxAmt>0.0</TaxAmt></detail></entityDetail>";
		Adempiere.startupEnvironment(true);	
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();	
		
		DocumentBuilder db = dbf.newDocumentBuilder();
	    Document doc = db.parse(new ByteArrayInputStream(message.getBytes()));
	    Element docEle = doc.getDocumentElement(); 
	    NodeList records = docEle.getElementsByTagName("detail");

	    	for(int i = 0 ; i < records.getLength();i++) {
				//check for detail = POS Order only. Other data will be handle in later brackets
	    		int len=records.getLength();
	    		String s=records.item(i).getFirstChild().getTextContent();
	    		System.out.println("Records Length=="+len);
	    	    //if (!records.item(i).getFirstChild().getTextContent().equals("POS Order") || !records.item(i).getFirstChild().getTextContent().equals("Standard Order"))
	    	  //  if (!records.item(i).getFirstChild().getTextContent().equals("Standard Order") )
	    	    	if((s.compareTo("Standard Order")==0) || (s.compareTo("POS Order")==0))
	    	    	{
	    	    X_I_Order order = new X_I_Order (Env.getCtx (), 0, null);
	    	    	    	    
		    	NodeList details = records.item(i).getChildNodes();
		    	for(int j = 0 ; j < details.getLength();j++) {
		    		int a1=details.getLength();
		    		System.out.println("details Length=="+a1);
		    		Node n = details.item(j);
		    		String column = n.getNodeName();
		    	    
		    		//get Customer Name
		    		if (column.equals(X_I_Order.COLUMNNAME_BPartnerValue))
		    	    	order.setBPartnerValue(n.getTextContent());
		    		/*
		    		 * added by shusmita
		    		 */
		    		if (column.equals(X_I_Order.COLUMNNAME_Address1))  
		    	    	order.setAddress1 (n.getTextContent());

		    		if (column.equals(X_I_Order.COLUMNNAME_Description))
		    	    	order.setDescription(n.getTextContent());
		    		
		    	    else if (column.equals(X_I_Order.COLUMNNAME_DateOrdered)) 
		    			order.setDateOrdered(Timestamp.valueOf(n.getTextContent()));
		    		// shusmita end
		    		
		    		//else if (column.equals(X_I_Order.COLUMNNAME_AD_Client_ID))
		    		//	order.set_ValueOfColumn(X_I_Order.COLUMNNAME_AD_Client_ID, Integer.parseInt(n.getTextContent()));
		    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_AD_Org_ID))
		    			order.setAD_Org_ID(Integer.parseInt(n.getTextContent()));//added rifat
	    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_DocTypeName))
		    			order.setDocTypeName((n.getTextContent()));
		    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_M_PriceList_ID))
		    			order.setM_PriceList_ID((Integer.parseInt(n.getTextContent())));
		    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_DocumentNo))
		    			order.setDocumentNo((n.getTextContent()));
		    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_PriceActual))
		    			order.setPriceActual(BigDecimal.valueOf(Double.parseDouble(n.getTextContent())));
		    		
		    		else if (column.equals(X_I_Order.COLUMNNAME_ProductValue))
		    		{
		    			order.setProductValue((n.getTextContent()));
		    			System.out.println("Product Value= "+n.getTextContent());
		    		}
		    		else if (column.equals(X_I_Order.COLUMNNAME_QtyOrdered))
		    			order.setQtyOrdered(BigDecimal.valueOf(Double.parseDouble(n.getTextContent())));
		    		
		    		//TODO red1 ImportOrder does not do anything with TaxAmt, maybe up to preset Tax_ID
		    		else if (column.equals(X_I_Order.COLUMNNAME_TaxAmt))
		    			order.setTaxAmt(BigDecimal.valueOf(Double.parseDouble(n.getTextContent())));	
		    	
		    		//TODO red1 lookup SalesRep for ID not implemented in ImportOrder, thus..
		    		else if (column.equals(X_I_Order.COLUMNNAME_SalesRep_ID))
		    			order.setSalesRep_ID(Integer.parseInt(n.getTextContent()));
		    		//red1 - ID should match exactly in ERP Server instance. 
		    		
		    		String text = n.getTextContent();
		    		System.out.println( "Node =  " + column + " Text = " + text);
		    	}
		    	order.save(); //saves each I_Order line for each Detail XML
		    	cnt++;
		    }
	    	    	else 
	    	    		continue;
	    }
	    	
	    	
	    	{
	    		//to handle import of other data such as payments or returns
	    	}
			    
		return (records.getLength()==cnt); //ensure the import orders are correct count to XML details
		
	}

	@Override
	protected void prepare() 
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			
			if (name.equals("Test"))
				p_Test = (String)para[i].getParameter();
			else if (name.equals("Link"))
				p_Link = (String)para[i].getParameter();
			else if (name.equals("LinkURL"))
				p_LinkURL = (String)para[i].getParameter();

			else
			{
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
			}
		}

	} 

	@Override
	protected String doIt() throws Exception {
		cnt=0;
		main(null);
		System.out.println("Queue is imported");
		return "Records imported? Lost count, maybe "+Integer.toString(cnt);
	}

}