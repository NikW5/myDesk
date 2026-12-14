
package com.psyduck.myDesk.benutzerschnittstelle;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.psyduck.myDesk.benutzerschnittstelle.layout.MainLayout;
import com.psyduck.myDesk.persistenz.Anhang;
import com.psyduck.myDesk.persistenz.AnhangRepository;
import com.psyduck.myDesk.persistenz.Benutzer;
import com.psyduck.myDesk.persistenz.BenutzerService;
import com.psyduck.myDesk.persistenz.Nachricht;
import com.psyduck.myDesk.persistenz.NachrichtService;
import com.psyduck.myDesk.security.AktuellerBenutzerService;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;

import jakarta.annotation.security.PermitAll;

@StyleSheet("styles.css")
@Route(value = "neue_nachricht", layout = MainLayout.class)
@PermitAll
public class NachrichtSendenView extends VerticalLayout
        implements BeforeEnterObserver {

    private final List<Anhang> anhaenge = new ArrayList<>();
    private final VerticalLayout anhangListe = new VerticalLayout();
    private final ComboBox<Benutzer> empfaenger = new ComboBox<>();
    private final TextField betreff = new TextField();
    private final TextArea nachricht = new TextArea();
    private final BenutzerService benutzerService;
    private final NachrichtService nachrichtService;
    private final AnhangRepository anhangRepository;
    private final AktuellerBenutzerService aktuellerBenutzerService;
    private final MessageSource messageSource;

    public NachrichtSendenView(
            BenutzerService benutzerService,
            NachrichtService nachrichtService,
            AnhangRepository anhangRepository,
            AktuellerBenutzerService aktuellerBenutzerService,
            MessageSource messageSource) {

        this.benutzerService = benutzerService;
        this.nachrichtService = nachrichtService;
        this.anhangRepository = anhangRepository;
        this.aktuellerBenutzerService = aktuellerBenutzerService;
        this.messageSource = messageSource;

        UI.getCurrent().getPage().setTitle(
                getText("nachricht.title")
        );

        initialisiereLayout();

        VerticalLayout nachrichtenPanel =
                erstelleNachrichtenPanel();

        baueOberflaeche(nachrichtenPanel);
    }

    private String getText(String schluessel) {
        return messageSource.getMessage(
                schluessel,
                null,
                schluessel,
                Locale.GERMAN
        );
    }

    private String getText(
            String schluessel,
            Object... argumente) {

        return messageSource.getMessage(
                schluessel,
                argumente,
                schluessel,
                Locale.GERMAN
        );
    }

    private void initialisiereLayout() {
        setSizeFull();
        setPadding(false);
        setSpacing(false);
        addClassName("nachricht-background");
    }

    private VerticalLayout erstelleKopfbereich() {

        H2 titel = new H2(
                getText("nachricht.heading")
        );

        titel.addClassName("nachricht-title");

        Span untertitel = new Span(
                getText("nachricht.subtitle")
        );

        untertitel.addClassName("nachricht-subtitle");

        VerticalLayout kopfbereich =
                new VerticalLayout(titel, untertitel);

        kopfbereich.setPadding(false);
        kopfbereich.setSpacing(false);

        return kopfbereich;
    }

    private void baueOberflaeche(
            VerticalLayout nachrichtenPanel) {

        VerticalLayout content = new VerticalLayout();

        content.setSizeFull();
        content.setPadding(true);
        content.setSpacing(true);
        content.addClassName("nachricht-content");

        content.add(
                erstelleKopfbereich(),
                nachrichtenPanel
        );

        content.expand(nachrichtenPanel);

        add(content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {

        String antwortAuf = event.getLocation()
                .getQueryParameters()
                .getParameters()
                .getOrDefault("antwortAuf", List.of())
                .stream()
                .findFirst()
                .orElse(null);

        if (antwortAuf == null) {
            return;
        }

        try {

            Integer nachrichtId =
                    Integer.valueOf(antwortAuf);

            Nachricht original =
                    nachrichtService.getEigeneNachricht(nachrichtId);

            if (original == null) {
                return;
            }

            if (!aktuellerBenutzerService.istGast()
                    && original.getAbsender() != null) {
                empfaenger.setValue(original.getAbsender());
            }

            String originalTitel = original.getTitel();

            if (originalTitel.startsWith("Re:")) {
                betreff.setValue(originalTitel);
            } else {
                betreff.setValue(
                        getText(
                                "nachricht.reply.subject",
                                originalTitel
                        )
                );
            }

            String zitierterInhalt = getText(
                    "nachricht.reply.content",
                    original.getAbsender() != null
                            ? original.getAbsender().getName()
                            : "Mein Demo-Postfach",
                    original.getTitel(),
                    original.getInhalt()
            );

            nachricht.setValue(zitierterInhalt);

        } catch (NumberFormatException | AccessDeniedException ignored) {
            // Ungültige oder fremde Nachrichten-ID wird ignoriert.
        }
    }


    private VerticalLayout erstelleNachrichtenPanel() {

        VerticalLayout panel = new VerticalLayout();

        panel.setSizeFull();
        panel.setPadding(true);
        panel.setSpacing(true);
        panel.addClassName("nachricht-panel");

        VerticalLayout formular =
                erstelleNachrichtenbereich();

        VerticalLayout anhangbereich =
                erstelleAnhangbereich();

        HorizontalLayout aktionen =
                erstelleSendenbereich();

        panel.add(
                formular,
                anhangbereich,
                aktionen
        );

        panel.expand(formular);

        return panel;
    }

    private VerticalLayout erstelleNachrichtenbereich() {

        VerticalLayout layout = new VerticalLayout();

        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();

        empfaenger.setLabel(
                getText("nachricht.field.recipient")
        );

        empfaenger.setItems(
                benutzerService.getBenutzer()
        );

        empfaenger.setItemLabelGenerator(
                Benutzer::getName
        );

        empfaenger.setWidthFull();
        empfaenger.addClassName("nachricht-field");

        Span demoEmpfaenger = new Span("Empfänger: Mein Demo-Postfach");
        demoEmpfaenger.setVisible(aktuellerBenutzerService.istGast());
        empfaenger.setVisible(!aktuellerBenutzerService.istGast());

        betreff.setLabel(
                getText("nachricht.field.subject")
        );

        betreff.setWidthFull();
        betreff.addClassName("nachricht-field");

        nachricht.setLabel(
                getText("nachricht.field.message")
        );

        nachricht.setWidthFull();
        nachricht.setHeight("250px");
        nachricht.addClassName("nachricht-message");

        if (aktuellerBenutzerService.istGast()) {
            layout.add(demoEmpfaenger, betreff, nachricht);
        } else {
            layout.add(empfaenger, betreff, nachricht);
        }

        return layout;
    }

    private VerticalLayout erstelleAnhangbereich() {

        VerticalLayout layout = new VerticalLayout();

        layout.setPadding(false);
        layout.setSpacing(true);
        layout.setWidthFull();

        Span anhangLabel = new Span(
                getText("nachricht.attachments.title")
        );

        anhangLabel.addClassName(
                "nachricht-attachment-title"
        );

        Upload upload = new Upload(
                UploadHandler.inMemory((metadata, bytes) -> {

                    Anhang anhang = new Anhang(
                            metadata.fileName(),
                            metadata.contentType(),
                            bytes
                    );

                    anhaenge.add(anhang);

                    anhangListe.add(
                            erstelleAnhang(anhang)
                    );
                })
        );

        upload.setMaxFiles(20);
        upload.setWidthFull();
        upload.addClassName("nachricht-upload");

        anhangListe.setPadding(false);
        anhangListe.setSpacing(true);
        anhangListe.setWidthFull();

        anhangListe.addClassName(
                "nachricht-attachments"
        );

        layout.add(
                anhangLabel,
                upload,
                anhangListe
        );

        return layout;
    }

    private Component erstelleAnhang(Anhang anhang) {

        HorizontalLayout layout = new HorizontalLayout();

        layout.setWidthFull();
        layout.setPadding(false);
        layout.setSpacing(true);

        layout.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        layout.addClassName("nachricht-attachment");

        Span icon = new Span();

        icon.addClassName("material-symbols-rounded");
        icon.setText("attach_file");
        icon.addClassName("nachricht-attachment-icon");

        Span dateiname = new Span(
                anhang.getDateiname()
        );

        dateiname.addClassName(
                "nachricht-attachment-name"
        );

        Button loeschen = new Button(
                VaadinIcon.TRASH.create(),
                event -> {
                    anhaenge.remove(anhang);
                    anhangListe.remove(layout);
                }
        );

        loeschen.addClassName(
                "nachricht-attachment-delete"
        );

        loeschen.setTooltipText(
                getText("nachricht.attachments.remove")
        );

        layout.add(
                icon,
                dateiname,
                loeschen
        );

        layout.expand(dateiname);

        return layout;
    }

    private HorizontalLayout erstelleSendenbereich() {

        HorizontalLayout layout = new HorizontalLayout();

        layout.setWidthFull();
        layout.setPadding(false);
        layout.setSpacing(true);

        layout.setJustifyContentMode(
                FlexComponent.JustifyContentMode.END
        );

        layout.addClassName("nachricht-actions");

        Button abbrechen = new Button(
                getText("nachricht.button.cancel"),
                VaadinIcon.CLOSE.create()
        );

        abbrechen.addThemeVariants(
                ButtonVariant.LUMO_TERTIARY
        );

        abbrechen.addClassName(
                "nachricht-cancel-button"
        );

        abbrechen.addClickListener(event ->
                getUI().ifPresent(
                        ui -> ui.navigate(PostfachView.class)
                )
        );

        Button senden = new Button(
                getText("nachricht.button.send"),
                VaadinIcon.PAPERPLANE.create()
        );

        senden.addThemeVariants(
                ButtonVariant.PRIMARY
        );

        senden.addClassName(
                "nachricht-send-button"
        );

        senden.addClickListener(event ->
                sendeNachricht()
        );

        layout.add(
                abbrechen,
                senden
        );

        return layout;
    }


    private void sendeNachricht() {

        boolean gast = aktuellerBenutzerService.istGast();
        Benutzer absender = aktuellerBenutzerService.getAktuellerBenutzer();
        Benutzer empfaengerBenutzer = empfaenger.getValue();

        if (!gast && absender == null) {
            Notification.show(
                    getText("nachricht.error.not_logged_in"),
                    3000,
                    Notification.Position.MIDDLE
            );
            return;
        }

        if (!gast && empfaengerBenutzer == null) {
            empfaenger.setInvalid(true);
            empfaenger.setErrorMessage(
                    getText("nachricht.validation.recipient")
            );
            return;
        }

        if (betreff.getValue() == null || betreff.getValue().trim().isEmpty()) {
            betreff.setInvalid(true);
            betreff.setErrorMessage(getText("nachricht.validation.subject"));
            return;
        }

        if (nachricht.getValue() == null || nachricht.getValue().trim().isEmpty()) {
            nachricht.setInvalid(true);
            nachricht.setErrorMessage(getText("nachricht.validation.message"));
            return;
        }

        empfaenger.setInvalid(false);
        betreff.setInvalid(false);
        nachricht.setInvalid(false);

        try {
            if (gast) {
                // Nachricht und Anhänge werden in einer Transaktion gespeichert.
                nachrichtService.speichernDemo(
                        betreff.getValue().trim(),
                        nachricht.getValue(),
                        anhaenge
                );
            } else {
                Nachricht gespeicherteNachricht =
                        nachrichtService.speichern(
                                absender,
                                empfaengerBenutzer,
                                betreff.getValue().trim(),
                                nachricht.getValue()
                        );

                for (Anhang anhang : anhaenge) {
                    anhang.setNachricht(gespeicherteNachricht);
                    anhangRepository.save(anhang);
                }
            }

            Notification successNotification = createSubmitSuccess();
            successNotification.open();

            betreff.clear();
            nachricht.clear();
            empfaenger.clear();
            anhaenge.clear();
            anhangListe.removeAll();

            UI.getCurrent().getPage().executeJs(
                    "setTimeout(function() { window.location.href = 'postfach'; }, 2000);"
            );

        } catch (Exception e) {
            Notification errorNotification = createReportError();
            errorNotification.open();
            e.printStackTrace();
        }
    }

    public Notification createSubmitSuccess() {

        Notification notification =
                new Notification();

        notification.addThemeVariants(
                NotificationVariant.SUCCESS
        );

        Icon icon = VaadinIcon.CHECK_CIRCLE.create();

        HorizontalLayout layout =
                new HorizontalLayout(
                        icon,
                        new Text(
                                getText(
                                        "nachricht.notification.success"
                                )
                        )
                );

        Button closeBtn = createCloseBtn();

        closeBtn.addClickListener(
                e -> notification.close()
        );

        layout.addToEnd(closeBtn);

        layout.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        notification.add(layout);

        return notification;
    }

    public Notification createReportError() {

        Notification notification =
                new Notification();

        notification.addThemeVariants(
                NotificationVariant.ERROR
        );

        Icon icon = VaadinIcon.WARNING.create();

        HorizontalLayout layout =
                new HorizontalLayout(
                        icon,
                        new Text(
                                getText(
                                        "nachricht.notification.error"
                                )
                        )
                );

        Button closeBtn = createCloseBtn();

        closeBtn.addClickListener(
                e -> notification.close()
        );

        layout.addToEnd(closeBtn);

        layout.setAlignItems(
                FlexComponent.Alignment.CENTER
        );

        notification.add(layout);

        return notification;
    }

    public static Button createCloseBtn() {

        Button closeBtn = new Button(
                VaadinIcon.CLOSE.create()
        );

        return closeBtn;
    }
}
