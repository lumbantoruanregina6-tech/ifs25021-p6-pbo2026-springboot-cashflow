package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceUseCase;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicReference;

/** Halaman utama: ringkasan saldo, daftar transaksi, tambah, hapus, dan Generate AI. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Transaksi | Cashflow")
public class FinanceView extends VerticalLayout {
    private static final String COLOR = "color";
    private static final String FONT_SIZE = "font-size";
    private static final String KETERANGAN = "Keterangan";
    private final FinanceUseCase finance;
    private final FinanceAiUseCase financeAi;
    private final FinancePresenter presenter;
    private final FileStorage storage;
    private User user;

    private final Span totalValue = new Span("0");
    private final Span incomeValue = new Span();
    private final Span expenseValue = new Span();
    private final Span balanceValue = new Span();
    private final TextField search = new TextField();
    private final ComboBox<TransactionTypeFilter> typeFilter = new ComboBox<>();
    private final ComboBox<SortOption> sort = new ComboBox<>();
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);

    public FinanceView(IUserRepository users, FinanceUseCase finance, FinanceAiUseCase financeAi,
                       FinancePresenter presenter, FileStorage storage) {
        this.finance = finance;
        this.financeAi = financeAi;
        this.presenter = presenter;
        this.storage = storage;
        this.user = AuthSession.currentUser(users);
        setSizeFull();
        if (user == null) return; // MainLayout akan mengarahkan ke login
        build();
        refresh();
    }

    // ---------------- UI ----------------
    private void build() {
        HorizontalLayout cards = new HorizontalLayout(
                summaryCard("Total Transaksi", totalValue), summaryCard("Pemasukan", incomeValue),
                summaryCard("Pengeluaran", expenseValue), summaryCard("Saldo", balanceValue));
        cards.setWidthFull();
        cards.getStyle().set("flex-wrap", "wrap");

        search.setPlaceholder("Cari keterangan...");
        search.setClearButtonVisible(true);
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setLabel("Tipe");
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.setAllowCustomValue(false);
        typeFilter.addValueChangeListener(e -> refresh());

        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setLabel("Urutkan");
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button(VaadinIcon.REFRESH.create(), e -> refresh());
        reload.setAriaLabel("Muat ulang");
        Button aiButton = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAiDialog());
        Button addIncome = new Button("Pemasukan", VaadinIcon.PLUS.create(), e -> openForm(TransactionType.INCOME));
        addIncome.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        Button addExpense = new Button("Pengeluaran", VaadinIcon.MINUS.create(), e -> openForm(TransactionType.EXPENSE));
        addExpense.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sort, reload, aiButton, addIncome, addExpense);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        configureGrid();
        add(cards, toolbar, grid);
        expand(grid);
    }

    private PageCard summaryCard(String title, Span value) {
        Span label = new Span(title);
        label.getStyle().set(COLOR, "var(--lumo-secondary-text-color)").set(FONT_SIZE, "var(--lumo-font-size-s)");
        value.getStyle().set(FONT_SIZE, "var(--lumo-font-size-xl)").set("font-weight", "600");
        Div box = new Div(label, new Div(value));
        PageCard card = new PageCard(null, box);
        card.getStyle().set("flex", "1 1 200px");
        return card;
    }

    private void configureGrid() {
        grid.addColumn(Transaction::getId).setHeader("ID").setSortable(true).setFlexGrow(0).setWidth("90px");
        grid.addColumn(Transaction::getDescription).setHeader(KETERANGAN).setSortable(true).setFlexGrow(2);
        grid.addColumn(t -> presenter.formatMoney(t.getAmount())).setHeader("Jumlah")
                .setComparator(Comparator.comparingLong(Transaction::getAmount)).setFlexGrow(1);
        grid.addComponentColumn(this::typeBadge).setHeader("Tipe")
                .setComparator(Comparator.comparing(Transaction::getType)).setFlexGrow(1);
        grid.addComponentColumn(this::proofCell).setHeader("Bukti").setFlexGrow(0).setWidth("110px");
        grid.addColumn(t -> presenter.formatDate(t.getCreatedAt())).setHeader("Waktu")
                .setComparator(Comparator.comparing(Transaction::getCreatedAt)).setFlexGrow(1);
        grid.addComponentColumn(t -> {
            Button del = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(t));
            del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            del.setAriaLabel("Hapus transaksi " + t.getId());
            return del;
        }).setHeader("Aksi").setFlexGrow(0).setWidth("90px");
        GridStyles.apply(grid);
    }

    private Span typeBadge(Transaction t) {
        Span s = new Span(t.getType().label());
        boolean income = t.getType() == TransactionType.INCOME;
        s.getStyle().set(COLOR, income ? "var(--lumo-success-text-color)" : "var(--lumo-error-text-color)")
                .set("font-weight", "600");
        return s;
    }

    private Div proofCell(Transaction t) {
        Div cell = new Div();
        if (t.hasProof()) {
            Image thumb = new Image(storage.urlOf(t.getProofPath()), "Bukti transaksi " + t.getId());
            thumb.setHeight("36px");
            thumb.getStyle().set("cursor", "pointer").set("border-radius", "4px");
            thumb.addClickListener(e -> new ImagePreviewDialog(storage.urlOf(t.getProofPath()),
                    "Bukti transaksi #" + t.getId()).open());
            cell.add(thumb);
        } else {
            cell.add(new Span("-"));
        }
        return cell;
    }

    // ---------------- data ----------------
    private void refresh() {
        try {
            List<Transaction> items = finance.listTransactions(user.getId(), search.getValue(),
                    typeFilter.getValue(), sort.getValue());
            grid.setItems(items);
            FinanceUseCase.Summary s = finance.getSummary(user.getId());
            totalValue.setText(String.valueOf(s.count()));
            incomeValue.setText(presenter.formatMoney(s.income()));
            expenseValue.setText(presenter.formatMoney(s.expense()));
            balanceValue.setText(presenter.formatMoney(s.balance()));
        } catch (DomainException e) {
            Toast.error(e.getMessage());
        }
    }

    // ---------------- tambah ----------------
    private void openForm(TransactionType type) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(type == TransactionType.INCOME ? "Tambah Pemasukan" : "Tambah Pengeluaran");
        dialog.setWidth("min(92vw, 460px)");

        TextField description = new TextField(KETERANGAN);
        description.setWidthFull();
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setWidthFull();
        amount.setHelperText("Angka bulat tanpa titik/koma, mis. 150000");
        UploadField proof = new UploadField();
        Span proofLabel = new Span("Bukti transaksi (opsional, gambar maks. 5 MB)");
        proofLabel.getStyle().set(FONT_SIZE, "var(--lumo-font-size-s)");
        dialog.add(new VerticalLayout(description, amount, proofLabel, proof.component()));

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = new Button("Simpan", e -> {
            String stored = null;
            try {
                if (proof.hasFile()) stored = storage.store(proof.fileName(), proof.data());
                Transaction t = finance.addTransaction(user.getId(), description.getValue(),
                        amount.getValue(), type, stored);
                Toast.success(presenter.addedMessage(t));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                if (stored != null) storage.delete(stored);
                Toast.error(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    // ---------------- hapus ----------------
    private void confirmDelete(Transaction t) {
        ConfirmDialog confirm = new ConfirmDialog();
        confirm.setHeader("Hapus transaksi?");
        confirm.setText("Transaksi \"" + t.getDescription() + "\" akan dihapus permanen.");
        confirm.setCancelable(true);
        confirm.setCancelText("Batal");
        confirm.setConfirmText("Hapus");
        confirm.setConfirmButtonTheme("error primary");
        confirm.addConfirmListener(e -> {
            try {
                finance.deleteTransaction(user.getId(), t.getId());
                Toast.success(presenter.deletedMessage(t.getId()));
                refresh();
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            }
        });
        confirm.open();
    }

    // ---------------- Generate AI ----------------
    private void openAiDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Generate Transaksi dengan AI");
        dialog.setWidth("min(94vw, 640px)");

        TextArea prompt = new TextArea("Ceritakan transaksimu");
        prompt.setWidthFull();
        prompt.setMinHeight("120px");
        prompt.setPlaceholder("Contoh: Hari ini gajian 5 juta, beli makan siang 25 ribu, bayar parkir 5 ribu");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        Paragraph hint = new Paragraph("AI akan menyusun daftar transaksi. Periksa hasilnya sebelum disimpan.");
        hint.getStyle().set("margin", "0").set(COLOR, "var(--lumo-secondary-text-color)");

        Grid<AiGeneratedTransaction> preview = new Grid<>(AiGeneratedTransaction.class, false);
        preview.addColumn(AiGeneratedTransaction::description).setHeader(KETERANGAN).setFlexGrow(2);
        preview.addColumn(i -> presenter.formatMoney(i.amount())).setHeader("Jumlah");
        preview.addColumn(i -> i.type().label()).setHeader("Tipe");
        preview.setAllRowsVisible(true);
        preview.setVisible(false);

        AtomicReference<List<AiGeneratedTransaction>> generated = new AtomicReference<>(List.of());
        Button cancel = new Button("Tutup", e -> dialog.close());
        Button process = new Button("Proses AI");
        process.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button saveAll = new Button("Simpan Semua");
        saveAll.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);
        saveAll.setEnabled(false);

        process.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            progress.setVisible(true);
            process.setEnabled(false);
            saveAll.setEnabled(false);
            ui.setPollInterval(400);
            CompletableFuture.supplyAsync(() -> {
                try {
                    return financeAi.generateTransactions(text);
                } catch (DomainException ex) {
                    throw new CompletionException(ex);
                }
            }).whenComplete((items, err) -> ui.access(() -> {
                ui.setPollInterval(-1);
                progress.setVisible(false);
                process.setEnabled(true);
                if (err != null) {
                    Throwable cause = err.getCause() != null ? err.getCause() : err;
                    Toast.error(cause.getMessage());
                    return;
                }
                generated.set(items);
                preview.setItems(items);
                preview.setVisible(true);
                saveAll.setEnabled(true);
            }));
        });

        saveAll.addClickListener(e -> {
            try {
                List<Transaction> saved = financeAi.saveGeneratedTransactions(user.getId(), generated.get());
                Toast.success(presenter.generatedMessage(saved.size()));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            }
        });

        dialog.add(new VerticalLayout(prompt, hint, progress, preview));
        dialog.getFooter().add(cancel, process, saveAll);
        dialog.open();
    }
}