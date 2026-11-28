package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25034springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Dashboard Cashflow: kartu saldo, cari/filter/urut, tambah, hapus, bukti zoom, Generate AI. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Cashflow")
public class FinanceView extends ProtectedView {

    private final FinanceUseCase finance;
    private final FinanceAiUseCase financeAi;
    private final FinancePresenter presenter;
    private final FileStorage fileStorage;

    private final Grid<Transaction> grid = new Grid<>();
    private final TextField search = new TextField("Cari keterangan");
    private final Select<TransactionTypeFilter> filter = new Select<>();
    private final Select<SortOption> sort = new Select<>();
    private final Span totalValue = new Span();
    private final Span incomeValue = new Span();
    private final Span expenseValue = new Span();
    private final Span balanceValue = new Span();

    public FinanceView(IUserRepository userRepository, FinanceUseCase finance, FinanceAiUseCase financeAi,
                       FinancePresenter presenter, FileStorage fileStorage) {
        super(userRepository);
        this.finance = finance;
        this.financeAi = financeAi;
        this.presenter = presenter;
        this.fileStorage = fileStorage;
    }

    @Override
    protected void build() {
        add(buildSummary(), buildToolbar(), buildGrid());
        expand(grid);
        refresh();
    }

    // ---------- UI ----------

    private HorizontalLayout buildSummary() {
        HorizontalLayout row = new HorizontalLayout(
                card("Total transaksi", totalValue),
                card("Pemasukan", incomeValue),
                card("Pengeluaran", expenseValue),
                card("Saldo", balanceValue));
        row.setWidthFull();
        row.getStyle().set("flex-wrap", "wrap");
        return row;
    }

    private Div card(String title, Span value) {
        Span label = new Span(title);
        label.addClassName("summary-label");
        value.addClassName("summary-value");
        Div card = new Div(label, value);
        card.addClassName("summary-card");
        return card;
    }

    private HorizontalLayout buildToolbar() {
        search.setPlaceholder("Ketik keterangan...");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        filter.setLabel("Tipe");
        filter.setItems(TransactionTypeFilter.values());
        filter.setItemLabelGenerator(TransactionTypeFilter::label);
        filter.setValue(TransactionTypeFilter.ALL);
        filter.addValueChangeListener(e -> refresh());

        sort.setLabel("Urutan");
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat Ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button ai = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAiDialog());
        Button income = new Button("Tambah Pemasukan", VaadinIcon.PLUS.create(),
                e -> openAddDialog(TransactionType.INCOME));
        income.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        Button expense = new Button("Tambah Pengeluaran", VaadinIcon.MINUS.create(),
                e -> openAddDialog(TransactionType.EXPENSE));
        expense.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout toolbar = new HorizontalLayout(search, filter, sort, reload, ai, income, expense);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.BASELINE);
        toolbar.getStyle().set("flex-wrap", "wrap");
        return toolbar;
    }

    private Grid<Transaction> buildGrid() {
        GridStyles.apply(grid);
        grid.addColumn(Transaction::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Transaction::getDescription).setHeader("Keterangan").setSortable(true).setFlexGrow(3);
        grid.addColumn(t -> presenter.formatMoney(t.getAmount())).setHeader("Jumlah")
                .setComparator(Transaction::getAmount).setAutoWidth(true);
        grid.addComponentColumn(t -> {
            Span badge = new Span(t.getType().label());
            badge.getElement().getThemeList().add(
                    t.getType() == TransactionType.INCOME ? "badge success" : "badge error");
            return badge;
        }).setHeader("Tipe").setComparator(Transaction::getType).setAutoWidth(true);
        grid.addComponentColumn(this::proofCell).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(t -> presenter.formatDate(t.getCreatedAt())).setHeader("Waktu")
                .setComparator(Transaction::getCreatedAt).setAutoWidth(true);
        grid.addComponentColumn(t -> {
            Button delete = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(t));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            delete.setAriaLabel("Hapus transaksi " + t.getId());
            return delete;
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        grid.setSizeFull();
        return grid;
    }

    private com.vaadin.flow.component.Component proofCell(Transaction t) {
        if (t.getProofPath() == null) {
            return new Span("-");
        }
        String url = "/uploads/" + t.getProofPath();
        Image thumb = new Image(url, "");
        thumb.setHeight("36px");
        Button open = new Button(thumb, e -> new ImagePreviewDialog("Bukti transaksi " + t.getId(), url).open());
        open.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        open.setAriaLabel("Lihat bukti transaksi " + t.getId());
        return open;
    }

    // ---------- data ----------

    private void refresh() {
        grid.setItems(finance.listTransactions(user.getId(), search.getValue(), filter.getValue(), sort.getValue()));
        FinanceUseCase.Summary summary = finance.getSummary(user.getId());
        totalValue.setText(String.valueOf(summary.count()));
        incomeValue.setText(presenter.formatMoney(summary.income()));
        expenseValue.setText(presenter.formatMoney(summary.expense()));
        balanceValue.setText(presenter.formatMoney(summary.balance()));
    }

    // ---------- dialog tambah ----------

    private void openAddDialog(TransactionType type) {
        AppDialog dialog = new AppDialog("Tambah " + type.label(), type.label());
        TextField description = new TextField("Keterangan");
        description.setWidthFull();
        description.setRequired(true);
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setHelperText("Angka bulat, contoh: 25000");
        amount.setWidthFull();
        amount.setRequired(true);

        String[] fileName = new String[1];
        byte[][] fileData = new byte[1][];
        Upload upload = new Upload();
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setUploadHandler(UploadHandler.inMemory((metadata, data) -> {
            fileName[0] = metadata.fileName();
            fileData[0] = data;
        }));

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan transaksi");

        VerticalLayout body = new VerticalLayout(description, amount, new Span("Bukti transaksi (opsional)"),
                upload, progress);
        body.setPadding(false);
        dialog.add(body);

        dialog.addAction("Batal", dialog::close, false);
        Button[] save = new Button[1];
        save[0] = dialog.addAction("Simpan", () -> {
            progress.setVisible(true);
            save[0].setEnabled(false);
            String proof = null;
            try {
                if (fileData[0] != null) {
                    proof = fileStorage.store(fileName[0], fileData[0]);
                }
                Transaction saved = finance.addTransaction(user.getId(), description.getValue(),
                        amount.getValue(), type, proof);
                Notify.success(presenter.addedMessage(saved));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                if (proof != null) {
                    fileStorage.delete(proof);
                }
                Notify.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save[0].setEnabled(true);
            }
        }, true);
        dialog.open();
    }

    // ---------- hapus ----------

    private void confirmDelete(Transaction t) {
        AppDialog dialog = new AppDialog("Hapus Transaksi", "Konfirmasi");
        dialog.add(new Span("Hapus " + presenter.formatTransaction(t) + " ? Tindakan ini tidak dapat dibatalkan."));
        dialog.addAction("Batal", dialog::close, false);
        dialog.addAction("Hapus", () -> {
            try {
                Transaction removed = finance.deleteTransaction(user.getId(), t.getId());
                if (removed.getProofPath() != null) {
                    fileStorage.delete(removed.getProofPath());
                }
                Notify.success("Transaksi [" + t.getId() + "] dihapus");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        }, true);
        dialog.open();
    }

    // ---------- Generate AI ----------

    private void openAiDialog() {
        AppDialog dialog = new AppDialog("Generate Transaksi dengan AI", "AI");
        dialog.setWidth("720px");
        TextArea prompt = new TextArea("Catatan keuangan");
        prompt.setPlaceholder("Contoh: Hari ini gajian 5 juta, beli makan siang 25 ribu, bayar parkir 5 ribu");
        prompt.setWidthFull();
        prompt.setMinHeight("110px");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "AI sedang memproses");

        Grid<AiGeneratedTransaction> preview = new Grid<>();
        GridStyles.apply(preview);
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(3);
        preview.addColumn(a -> presenter.formatMoney(a.amount())).setHeader("Jumlah").setAutoWidth(true);
        preview.addColumn(a -> a.type().label()).setHeader("Tipe").setAutoWidth(true);
        preview.setHeight("220px");
        preview.setVisible(false);

        VerticalLayout body = new VerticalLayout(prompt, progress, preview);
        body.setPadding(false);
        dialog.add(body);

        dialog.addAction("Tutup", dialog::close, false);
        Button[] process = new Button[1];
        Button[] add = new Button[1];
        List<AiGeneratedTransaction>[] results = new List[1];

        process[0] = dialog.addAction("Proses AI", () -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            progress.setVisible(true);
            process[0].setEnabled(false);
            add[0].setEnabled(false);
            ui.setPollInterval(500);
            CompletableFuture.supplyAsync(() -> {
                try {
                    return financeAi.generateTransactions(text);
                } catch (DomainException e) {
                    throw new CompletionException(e);
                }
            }).whenComplete((items, error) -> ui.access(() -> {
                ui.setPollInterval(-1);
                progress.setVisible(false);
                process[0].setEnabled(true);
                if (error != null) {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;
                    Notify.error(cause.getMessage());
                    return;
                }
                results[0] = items;
                preview.setItems(items);
                preview.setVisible(true);
                add[0].setEnabled(true);
            }));
        }, false);

        add[0] = dialog.addAction("Tambahkan ke Catatan", () -> {
            try {
                List<Transaction> saved = financeAi.saveGeneratedTransactions(user.getId(), results[0]);
                Notify.success(saved.size() + " transaksi dari AI berhasil ditambahkan");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        }, true);
        add[0].setEnabled(false);
        dialog.open();
    }
}
