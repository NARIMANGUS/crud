package org.example.ui;

import org.example.model.Server;
import org.example.model.ServerQuery;
import org.example.service.ServerService;
import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class ServerController {
    private final ServerService service;
    private final ServerView view;
    private int page = 1;
    private boolean resetting;

    public ServerController(ServerService service, ServerView view) {
        this.service=service; this.view=view;
        view.search.addActionListener(e -> load(1));
        view.name.addActionListener(e -> load(1)); view.country.addActionListener(e -> load(1));
        view.status.addActionListener(e -> changed()); view.sort.addActionListener(e -> changed());
        view.descending.addActionListener(e -> changed()); view.size.addActionListener(e -> changed());
        view.reset.addActionListener(e -> {
            resetting=true;
            view.name.setText(""); view.country.setText(""); view.status.setSelectedIndex(0);
            view.sort.setSelectedIndex(0); view.descending.setSelected(false);
            resetting=false; load(1);
        });
        view.refresh.addActionListener(e -> load(page));
        view.previous.addActionListener(e -> load(page-1)); view.next.addActionListener(e -> load(page+1));
        view.create.addActionListener(e -> add()); view.edit.addActionListener(e -> edit()); view.delete.addActionListener(e -> delete());
    }

    public void start() { view.setVisible(true); load(1); }
    private void changed() { if(!resetting) load(1); }

    private void load(int requested) {
        ServerQuery query=view.query(); int size=view.pageSize();
        run(() -> service.search(query,requested,size), result -> {
            page=result.number(); view.showPage(result);
        });
    }
    private void add() {
        Server server=ServerEditor.show(view,null);
        if(server!=null) run(() -> {service.create(server);return true;}, ok -> load(1));
    }
    private void edit() {
        Server old=view.selected(); if(old==null)return;
        Server server=ServerEditor.show(view,old);
        if(server!=null) run(() -> service.update(server), ok -> {
            if(!ok)view.error("Запись больше не существует."); load(page);
        });
    }
    private void delete() {
        Server server=view.selected(); if(server==null)return;
        int choice=JOptionPane.showConfirmDialog(view,"Удалить сервер «"+server.getName()+"»?\nЭто действие нельзя отменить.",
                "Подтверждение удаления",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
        if(choice==JOptionPane.YES_OPTION)run(() -> service.delete(server.getId()),ok -> {
            if(!ok)view.error("Запись больше не существует."); load(page);
        });
    }
    private <T> void run(Callable<T> work, Consumer<T> success) {
        view.setBusy(true);
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception {return work.call();}
            @Override protected void done() {
                view.setBusy(false);
                try {success.accept(get());}
                catch(InterruptedException e){Thread.currentThread().interrupt();view.error("Операция прервана.");}
                catch(ExecutionException e){
                    Throwable cause=e.getCause(); cause.printStackTrace();
                    view.summary.setText("Ошибка операции · можно повторить");
                    view.error(cause.getMessage()+"\nПроверьте, запущена ли база данных, и попробуйте снова.");
                }
            }
        }.execute();
    }
}
