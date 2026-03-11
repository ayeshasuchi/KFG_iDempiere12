/******************************************************************************
 * Product: Posterita Ajax UI 												  *
 * Copyright (C) 2007 Posterita Ltd.  All Rights Reserved.                    *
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
 * Posterita Ltd., 3, Draper Avenue, Quatre Bornes, Mauritius                 *
 * or via info@posterita.org or http://www.posterita.org/                     *
 *****************************************************************************/

package org.sysnova.webui.window;

import java.util.Properties;

import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Window;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.zkoss.zhtml.Text;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Image;
import org.zkoss.zul.Separator;

/**
* Messagebox : Replaces ZK's Messagebox
*
* @author  Muntasim Munim
* @date    Aug 18, 2008
*/

public class Messagebox1 extends Window implements EventListener
{
	private static final long serialVersionUID = 1L;

	private String msg = new String("");
	private String imgSrc = new String("");
	
//	private Label lblMsg = new Label();
	private Text lblMsg = new Text();
	
	private Button btnPrint = new Button();
	
	private Image img = new Image();

	private int returnValue;
	

	/** A Print button. */
	public static final int PRINT = 0;
	
	/** A symbol consisting of a question mark in a circle. */
	public static final String QUESTION = "~./zul/img/msgbox/question.gif";
	
	/** A symbol consisting of an exclamation point in a triangle with a yellow background. */
	public static final String EXCLAMATION  = "~./zul/img/msgbox/exclamation.gif";
	
	/** A symbol of a lowercase letter i in a circle. */
	public static final String INFORMATION = "~./zul/img/msgbox/information.gif";
	
	/** A symbol consisting of a white X in a circle with a red background. */
	public static final String ERROR = "~./zul/img/msgbox/error.gif";
	
	/** Contains no symbols. */
	public static final String NONE = null;
	
	public Messagebox1()
	{
		super();
	}
	
	private void init()
	{
		Properties ctx = Env.getCtx();
		lblMsg.setValue(msg);
		
		btnPrint.setLabel(Util.cleanAmp(Msg.getMsg(ctx, "Print")));
		//btnPrint.setImage("/images/Ok16.png");
		btnPrint.addEventListener(Events.ON_CLICK, this);
		LayoutUtils.addSclass("action-text-button", btnPrint);

		
		Panel pnlMessage = new Panel();
		pnlMessage.setWidth("100%");
		pnlMessage.setStyle("text-align:left");
		pnlMessage.appendChild(lblMsg);

		Panel pnlImage = new Panel();
		
		img.setSrc(imgSrc);
		
		pnlImage.setWidth("100%");
		pnlImage.setStyle("text-align:center");
		pnlImage.appendChild(img);
				
		Hbox hbox = new Hbox();
		hbox.setWidth("100%");
 		
		hbox.appendChild(pnlImage);
		hbox.appendChild(pnlMessage);
		
		Hbox pnlButtons = new Hbox();
		pnlButtons.setWidth("100%");
		pnlButtons.setStyle("text-align:center");
		pnlButtons.appendChild(btnPrint);
		
		this.setWidth("100%");
		this.setBorder("normal");
		this.setContentStyle("background-color:#ffffff");
		this.setPosition("left, top");
		
		Separator blank = new Separator();
		blank.setOrient("vertical");
		blank.setHeight("5px");
		
		hbox.appendChild(blank);
		hbox.appendChild(pnlButtons);
				
		this.appendChild(hbox);
	}
	
	public int showPrint(String message, String title, int buttons, String icon)
	{
		this.msg = message;
		this.imgSrc = icon;
		
		init();
		btnPrint.setVisible(true);
		this.setTitle(title);
		this.setWidth("500px");
		this.setPosition("center");
		this.setClosable(true);
		this.setAttribute(Window.MODE_KEY, Window.MODE_MODAL);
		this.setSizable(true);
		
		this.setVisible(true);
		AEnv.showCenterScreen(this);
		
		return returnValue;
	}

	public static int showPrintDialog(String message, String title, int buttons, String icon) throws InterruptedException
	{
		Messagebox1 msg = new Messagebox1();
		return msg.showPrint(message, title, buttons, icon);
	}

	public void onEvent(Event event) throws Exception 
	{
		if (event == null)
			return;

		if (event.getTarget() == btnPrint)
		{
			returnValue = PRINT;
		}
		this.detach();
	}
}
