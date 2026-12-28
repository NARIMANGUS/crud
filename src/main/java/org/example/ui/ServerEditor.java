package org.example.ui;

import org.example.model.Server;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.Instant;

final class ServerEditor {
    private ServerEditor() {}
    static Server show(Window owner, Server original) {
        JTextField name=new JTextField(original==null?"":original.getName(),26);
        JTextField ipv4=new JTextField(original==null?"":original.getIpv4Address());
        JTextField ipv6=new JTextField(original==null||original.getIpv6Address()==null?"":original.getIpv6Address());
        JTextField country=new JTextField(original==null?"":original.getCountry());
        JTextField provider=new JTextField(original==null?"":original.getProvider());
        JTextField cpu=new JTextField(original==null?"1":String.valueOf(original.getCpuCores()));
        JTextField ram=new JTextField(original==null?"1024":String.valueOf(original.getRamMb()));
        JTextField disk=new JTextField(original==null?"20":String.valueOf(original.getDiskGb()));
        JTextField cost=new JTextField(original==null?"0.00":original.getMonthlyCost().toPlainString());
        JComboBox<Server.ServerStatus> status=new JComboBox<>(Server.ServerStatus.values());
        status.setSelectedItem(original==null?Server.ServerStatus.UNKNOWN:original.getStatus());
        JTextArea description=new JTextArea(original==null?"":original.getDescription(),3,26);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        JPanel form=new JPanel(new GridBagLayout()); form.setBorder(new EmptyBorder(8,12,8,12));
        GridBagConstraints c=new GridBagConstraints(); c.insets=new Insets(4,4,4,8); c.anchor=GridBagConstraints.NORTHWEST;
        String[] labels={"Название (3–50)","IPv4","IPv6 (необязательно)","Страна","Провайдер","Ядра CPU","RAM, МБ",
                "Диск, ГБ","Стоимость в месяц","Статус","Описание (1–255)"};
        JComponent[] inputs={name,ipv4,ipv6,country,provider,cpu,ram,disk,cost,status,new JScrollPane(description)};
        for(int i=0;i<labels.length;i++){
            c.gridy=i;c.gridx=0;c.weightx=0;c.fill=GridBagConstraints.NONE;form.add(new JLabel(labels[i]),c);
            c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;form.add(inputs[i],c);
        }
        while(true){
            int choice=JOptionPane.showConfirmDialog(owner,form,original==null?"Добавление сервера":"Редактирование сервера",
                    JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(choice!=JOptionPane.OK_OPTION)return null;
            try {
                String v6=ipv6.getText().strip(); if(v6.isEmpty())v6=null;
                int cores=Integer.parseInt(cpu.getText().strip()), memory=Integer.parseInt(ram.getText().strip());
                int storage=Integer.parseInt(disk.getText().strip());
                BigDecimal price=new BigDecimal(cost.getText().strip().replace(',','.'));
                Server.ServerStatus state=(Server.ServerStatus)status.getSelectedItem();
                if(original==null) return new Server(ipv4.getText().strip(),v6,name.getText().strip(),description.getText().strip(),
                        country.getText().strip(),provider.getText().strip(),cores,memory,storage,price,state);
                Instant now=Instant.now(); if(now.isBefore(original.getCreatedAt()))now=original.getCreatedAt();
                return new Server(original.getId(),original.getCreatedAt(),ipv4.getText().strip(),v6,name.getText().strip(),
                        description.getText().strip(),country.getText().strip(),provider.getText().strip(),cores,memory,storage,price,state,now);
            } catch(NumberFormatException e) {
                JOptionPane.showMessageDialog(owner,"CPU, RAM и диск должны быть целыми числами, стоимость — числом.",
                        "Проверьте поля",JOptionPane.WARNING_MESSAGE);
            } catch(IllegalArgumentException e) {
                JOptionPane.showMessageDialog(owner,e.getMessage(),"Проверьте поля",JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
