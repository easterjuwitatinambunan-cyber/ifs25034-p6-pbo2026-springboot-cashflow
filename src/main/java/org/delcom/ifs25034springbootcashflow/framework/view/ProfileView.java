package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends ProtectedView {

    private final UserUseCase userUseCase;
    private final FileStorage fileStorage;
    private String photoName;
    private byte[] photoBytes;

    public ProfileView(IUserRepository userRepository, UserUseCase userUseCase, FileStorage fileStorage) {
        super(userRepository);
        this.userUseCase = userUseCase;
        this.fileStorage = fileStorage;
    }

    @Override
    protected void build() {
        PageCard card = new PageCard("Profil");
        card.setWidthFull();
        card.setMaxWidth("640px");

        Avatar avatar = new Avatar(user.getFullName());
        avatar.setHeight("96px");
        avatar.setWidth("96px");
        if (user.getPhotoPath() != null) {
            avatar.setImage("/uploads/" + user.getPhotoPath());
        }

        TextField username = new TextField("Username");
        username.setValue(user.getUsername());
        username.setReadOnly(true);
        username.setWidthFull();
        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(user.getFullName());
        fullName.setWidthFull();
        PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diubah)");
        password.setWidthFull();

        Upload upload = new Upload();
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setUploadHandler(UploadHandler.inMemory((metadata, data) -> {
            photoName = metadata.fileName();
            photoBytes = data;
        }));

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan profil");

        Button save = new Button("Simpan Profil");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                if (photoBytes != null) {
                    userUseCase.updatePhoto(user.getId(), fileStorage.store(photoName, photoBytes));
                }
                userUseCase.updateProfile(user.getId(), fullName.getValue(), password.getValue());
                Notify.success("Profil berhasil disimpan");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });

        card.add(avatar, username, fullName, password, new com.vaadin.flow.component.html.Span("Foto profil"),
                upload, progress, save);
        add(card);
    }
}
