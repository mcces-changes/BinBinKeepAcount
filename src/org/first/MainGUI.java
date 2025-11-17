package org.first;
// File: MainGUI.java

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.Map;

public class MainGUI extends JFrame {
    private AccountingService accountingService;
    private JTabbedPane tabbedPane;

    // Main panel components
    private JLabel totalAssetsLabel;
    private JLabel accountCountLabel;
    private JLabel monthlyIncomeLabel;
    private JLabel monthlyExpenseLabel;
    private JLabel balanceLabel;
    private JTable recentTransactionsTable;
    private DefaultTableModel transactionsTableModel;

    // Account management components
    private JPanel accountsPanel;
    private DefaultListModel<Account> accountsListModel;
    private JList<Account> accountsList;

    // Category management components
    private JPanel categoriesPanel;
    private DefaultListModel<Category> categoriesListModel;
    private JList<Category> categoriesList;

    // Transaction components
    private JTable transactionsTable;
    private DefaultTableModel allTransactionsModel;

    public MainGUI() {
        accountingService = new AccountingService();
        accountingService.initializeDefaultCategories(); // Initialize default categories
        initializeSampleData();
        initComponents();
        setupLayout();
        updateMainDashboard();
        updateAccountsList();
        updateCategoriesList();
        updateTransactionsTable();
    }

    private void initializeSampleData() {
        // Check if accounts already exist
        List<Account> existingAccounts = accountingService.getAllAccounts();

        // Only add sample accounts if no accounts exist
        if (existingAccounts.isEmpty()) {
            // 添加示例账户
            accountingService.addAccount("招商银行储蓄卡", 8560.00, "CNY");
            accountingService.addAccount("现金", 3250.50, "CNY");
            accountingService.addAccount("支付宝余额", 3879.00, "CNY");

            // 添加示例交易记录
            List<Account> accounts = accountingService.getAllAccounts();
            List<Category> categories = accountingService.getAllCategories();

            if (!accounts.isEmpty() && !categories.isEmpty()) {
                accountingService.addTransaction(8500.00, accounts.get(0).getId(),
                        categories.stream().filter(c -> c.getName().equals("工资")).findFirst().get().getId(),
                        "一月工资", TransactionType.INCOME);

                accountingService.addTransaction(85.50, accounts.get(0).getId(),
                        categories.stream().filter(c -> c.getName().equals("餐饮")).findFirst().get().getId(),
                        "午餐", TransactionType.EXPENSE);

                accountingService.addTransaction(12.00, accounts.get(0).getId(),
                        categories.stream().filter(c -> c.getName().equals("交通")).findFirst().get().getId(),
                        "地铁", TransactionType.EXPENSE);

                accountingService.addTransaction(299.00, accounts.get(0).getId(),
                        categories.stream().filter(c -> c.getName().equals("购物")).findFirst().get().getId(),
                        "购买日用品", TransactionType.EXPENSE);
            }
        }
    }

    private void initComponents() {
        setTitle("📊 彬彬记账 v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Initialize main components
        initMainComponents();

        // Initialize account management components
        initAccountsComponents();

        // Initialize category management components
        initCategoriesComponents();

        // Initialize transaction components
        initTransactionsComponents();

        // Initialize reports components
        initReportsComponents();
    }

    private void initMainComponents() {
        totalAssetsLabel = new JLabel("总资产: ¥0.00");
        accountCountLabel = new JLabel("账户数: 0");
        monthlyIncomeLabel = new JLabel("本月收入: ¥0.00");
        monthlyExpenseLabel = new JLabel("本月支出: ¥0.00");
        balanceLabel = new JLabel("结余: ¥0.00");

        // Set font styles
        Font labelFont = new Font("微软雅黑", Font.BOLD, 16);
        totalAssetsLabel.setFont(labelFont);
        monthlyIncomeLabel.setFont(labelFont);
        monthlyExpenseLabel.setFont(labelFont);
        balanceLabel.setFont(labelFont);

        // Recent transactions table
        String[] columnNames = {"日期", "类型", "分类", "金额", "描述"};
        transactionsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recentTransactionsTable = new JTable(transactionsTableModel);
        recentTransactionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void initAccountsComponents() {
        accountsPanel = new JPanel(new BorderLayout());
        accountsListModel = new DefaultListModel<>();
        accountsList = new JList<>(accountsListModel);
        accountsList.setCellRenderer(new AccountListCellRenderer());
        accountsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void initCategoriesComponents() {
        categoriesPanel = new JPanel(new BorderLayout());
        categoriesListModel = new DefaultListModel<>();
        categoriesList = new JList<>(categoriesListModel);
        categoriesList.setCellRenderer(new CategoryListCellRenderer());
        categoriesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void initTransactionsComponents() {
        // Add ID column but it will be hidden
        String[] columnNames = {"ID", "日期", "类型", "分类", "账户", "金额", "描述"};
        allTransactionsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // Hide the ID column (column 0)
                if (column == 0) {
                    return String.class;
                }
                return super.getColumnClass(column);
            }
        };
        transactionsTable = new JTable(allTransactionsModel);
        transactionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Hide the ID column
        transactionsTable.getColumnModel().getColumn(0).setMinWidth(0);
        transactionsTable.getColumnModel().getColumn(0).setMaxWidth(0);
    }

    private void deleteSelectedTransaction() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条交易记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get transaction ID from the selected row
        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除这条交易记录吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            try {
                // Get the transaction ID from the hidden ID column
                String transactionId = (String) allTransactionsModel.getValueAt(selectedRow, 0);

                if (transactionId != null && accountingService.removeTransaction(transactionId)) {
                    updateTransactionsTable();
                    updateMainDashboard();
                    JOptionPane.showMessageDialog(this, "交易记录删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "删除交易记录失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "删除交易记录时发生错误：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void initReportsComponents() {
        // Reports panel will be generated dynamically
    }

    private void setupLayout() {
        // Main panel layout
        JPanel mainPanel = createMainPanel();
        tabbedPane.addTab("🏠 主页", mainPanel);

        // Account management panel layout
        JPanel accountsManagementPanel = createAccountsManagementPanel();
        tabbedPane.addTab("🏦 账户管理", accountsManagementPanel);

        // Category management panel layout
        JPanel categoriesManagementPanel = createCategoriesManagementPanel();
        tabbedPane.addTab("🏷️ 分类管理", categoriesManagementPanel);

        // Transactions panel layout
        JPanel transactionsPanel = createTransactionsPanel();
        tabbedPane.addTab("📋 交易记录", transactionsPanel);

        // Reports panel layout
        JPanel reportsPanel = createReportsPanel();
        tabbedPane.addTab("📊 统计报表", reportsPanel);

        add(tabbedPane);
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top overview panel
        JPanel overviewPanel = new JPanel(new GridLayout(1, 3, 10, 0));

        // Account overview card
        JPanel accountOverviewCard = new JPanel();
        accountOverviewCard.setBorder(BorderFactory.createTitledBorder("账户总览"));
        accountOverviewCard.setLayout(new BoxLayout(accountOverviewCard, BoxLayout.Y_AXIS));
        accountOverviewCard.add(totalAssetsLabel);
        accountOverviewCard.add(Box.createVerticalStrut(10));
        accountOverviewCard.add(accountCountLabel);

        // Finance overview card
        JPanel financeOverviewCard = new JPanel();
        financeOverviewCard.setBorder(BorderFactory.createTitledBorder("收支统计"));
        financeOverviewCard.setLayout(new BoxLayout(financeOverviewCard, BoxLayout.Y_AXIS));
        financeOverviewCard.add(monthlyIncomeLabel);
        financeOverviewCard.add(Box.createVerticalStrut(10));
        financeOverviewCard.add(monthlyExpenseLabel);
        financeOverviewCard.add(Box.createVerticalStrut(10));
        financeOverviewCard.add(balanceLabel);

        // Quick actions card
        JPanel quickActionsCard = new JPanel();
        quickActionsCard.setBorder(BorderFactory.createTitledBorder("快捷操作"));
        quickActionsCard.setLayout(new BoxLayout(quickActionsCard, BoxLayout.Y_AXIS));

        JButton addIncomeButton = new JButton("➕ 添加收入");
        addIncomeButton.addActionListener(e -> showAddTransactionDialog(TransactionType.INCOME));
        quickActionsCard.add(addIncomeButton);

        JButton addExpenseButton = new JButton("➕ 添加支出");
        addExpenseButton.addActionListener(e -> showAddTransactionDialog(TransactionType.EXPENSE));
        quickActionsCard.add(addExpenseButton);

        JButton viewReportsButton = new JButton("📊 统计报表");
        viewReportsButton.addActionListener(e -> tabbedPane.setSelectedIndex(4));
        quickActionsCard.add(viewReportsButton);

        overviewPanel.add(accountOverviewCard);
        overviewPanel.add(financeOverviewCard);
        overviewPanel.add(quickActionsCard);

        // Recent transactions panel
        JPanel recentTransactionsPanel = new JPanel(new BorderLayout());
        recentTransactionsPanel.setBorder(BorderFactory.createTitledBorder("最近交易记录"));
        recentTransactionsPanel.add(new JScrollPane(recentTransactionsTable), BorderLayout.CENTER);

        JButton viewAllTransactionsButton = new JButton("查看更多交易记录");
        viewAllTransactionsButton.addActionListener(e -> tabbedPane.setSelectedIndex(3));
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(viewAllTransactionsButton);

        panel.add(overviewPanel, BorderLayout.NORTH);
        panel.add(recentTransactionsPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAccountsManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addAccountButton = new JButton("创建新账户");
        addAccountButton.addActionListener(e -> showAddAccountDialog());
        topPanel.add(addAccountButton);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JScrollPane(accountsList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton editAccountButton = new JButton("编辑");
        editAccountButton.addActionListener(e -> editSelectedAccount());
        JButton deleteAccountButton = new JButton("删除");
        deleteAccountButton.addActionListener(e -> deleteSelectedAccount());
        buttonPanel.add(editAccountButton);
        buttonPanel.add(deleteAccountButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(listPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCategoriesManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addCategoryButton = new JButton("+ 新建分类");
        addCategoryButton.addActionListener(e -> showAddCategoryDialog());
        topPanel.add(addCategoryButton);

        JComboBox<String> filterComboBox = new JComboBox<>(new String[]{"全部", "收入", "支出"});
        filterComboBox.addActionListener(e -> updateCategoriesList((String) filterComboBox.getSelectedItem()));
        topPanel.add(new JLabel("类型筛选:"));
        topPanel.add(filterComboBox);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JScrollPane(categoriesList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton editCategoryButton = new JButton("编辑");
        editCategoryButton.addActionListener(e -> editSelectedCategory());
        JButton deleteCategoryButton = new JButton("删除");
        deleteCategoryButton.addActionListener(e -> deleteSelectedCategory());
        buttonPanel.add(editCategoryButton);
        buttonPanel.add(deleteCategoryButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(listPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addTransactionButton = new JButton("➕ 添加交易");
        addTransactionButton.addActionListener(e -> showAddTransactionDialog(null));

        JButton deleteTransactionButton = new JButton("🗑️ 删除交易");
        deleteTransactionButton.addActionListener(e -> deleteSelectedTransaction());

        topPanel.add(addTransactionButton);
        topPanel.add(deleteTransactionButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(transactionsTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("时间范围:"));
        String[] timeRanges = new String[]{"2025年1月", "2025年2月", "2025年3月", "2025年4月", "2025年5月", "2025年6月", "2025年7月", "2025年8月", "2025年9月", "2025年10月", "2025年11月", "2025年12月"};
        JComboBox<String> timeRangeComboBox = new JComboBox<>(timeRanges);
        topPanel.add(timeRangeComboBox);

        panel.add(topPanel, BorderLayout.NORTH);

        // Report content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        // Overview title
        JLabel overviewLabel = new JLabel("收支概览:");
        overviewLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        contentPanel.add(overviewLabel);

        // Chart placeholder
        JPanel chartPlaceholder = new JPanel();
        chartPlaceholder.setPreferredSize(new Dimension(800, 200));
        chartPlaceholder.setBackground(Color.LIGHT_GRAY);
        chartPlaceholder.add(new JLabel("[饼图展示各类别支出占比]"));
        contentPanel.add(chartPlaceholder);

        // Income details
        JPanel incomePanel = new JPanel();
        incomePanel.setLayout(new BoxLayout(incomePanel, BoxLayout.Y_AXIS));
        incomePanel.setBorder(BorderFactory.createTitledBorder("收入明细"));
        incomePanel.add(new JLabel("💰 工资     ¥8,500     ████████████████ 95%"));
        incomePanel.add(new JLabel("🏆 奖金     ¥300       ██████ 3%"));
        incomePanel.add(new JLabel("📈 投资收益 ¥150       ███ 2%"));
        contentPanel.add(incomePanel);

        // Expense details
        JPanel expensePanel = new JPanel();
        expensePanel.setLayout(new BoxLayout(expensePanel, BoxLayout.Y_AXIS));
        expensePanel.setBorder(BorderFactory.createTitledBorder("支出明细"));
        expensePanel.add(new JLabel("🍽️ 餐饮     ¥1,250     ████████████ 35%"));
        expensePanel.add(new JLabel("🛍️ 购物     ¥899       ████████ 25%"));
        expensePanel.add(new JLabel("🚗 交通     ¥450       █████ 12%"));
        expensePanel.add(new JLabel("🎮 娱乐     ¥680       ███████ 19%"));
        expensePanel.add(new JLabel("🏠 住房     ¥900       ████████ 9%"));
        contentPanel.add(expensePanel);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton exportButton = new JButton("导出报表");
        bottomPanel.add(exportButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void showAddAccountDialog() {
        JDialog dialog = new JDialog(this, "创建新账户", true);
        dialog.setSize(350, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("账户名称:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(15);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("初始余额:"), gbc);
        gbc.gridx = 1;
        JTextField balanceField = new JTextField(15);
        panel.add(balanceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("货币类型:"), gbc);
        gbc.gridx = 1;
        JTextField currencyField = new JTextField("CNY", 15);
        panel.add(currencyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("确认创建");
        confirmButton.addActionListener(e -> {
            try {
                String name = nameField.getText();
                double balance = Double.parseDouble(balanceField.getText());
                String currency = currencyField.getText();

                accountingService.addAccount(name, balance, currency);
                updateAccountsList();
                updateMainDashboard();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的数字格式！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showAddCategoryDialog() {
        JDialog dialog = new JDialog(this, "新建分类", true);
        dialog.setSize(350, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("分类名称:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(15);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("图标:"), gbc);
        gbc.gridx = 1;
        JTextField iconField = new JTextField(15);
        panel.add(iconField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("类型:"), gbc);
        gbc.gridx = 1;
        JComboBox<CategoryType> typeComboBox = new JComboBox<>(CategoryType.values());
        panel.add(typeComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("确认创建");
        confirmButton.addActionListener(e -> {
            String name = nameField.getText();
            String icon = iconField.getText();
            CategoryType type = (CategoryType) typeComboBox.getSelectedItem();

            accountingService.addCategory(name, icon, type);
            updateCategoriesList();
            dialog.dispose();
        });
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showAddTransactionDialog(TransactionType presetType) {
        JDialog dialog = new JDialog(this, "添加交易", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Transaction type
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("交易类型:"), gbc);
        gbc.gridx = 1;
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ButtonGroup typeGroup = new ButtonGroup();
        JRadioButton incomeRadio = new JRadioButton("收入");
        JRadioButton expenseRadio = new JRadioButton("支出");
        typeGroup.add(incomeRadio);
        typeGroup.add(expenseRadio);

        if (presetType == TransactionType.INCOME) {
            incomeRadio.setSelected(true);
        } else if (presetType == TransactionType.EXPENSE) {
            expenseRadio.setSelected(true);
        } else {
            expenseRadio.setSelected(true);
        }

        typePanel.add(incomeRadio);
        typePanel.add(expenseRadio);
        panel.add(typePanel, gbc);

        // Amount
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("金额:"), gbc);
        gbc.gridx = 1;
        JTextField amountField = new JTextField(15);
        panel.add(amountField, gbc);

        // Account
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("账户:"), gbc);
        gbc.gridx = 1;
        JComboBox<Account> accountComboBox = new JComboBox<>();

        // After creating accountComboBox, add this custom renderer
accountComboBox.setRenderer(new DefaultListCellRenderer() {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
            boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof Account) {
            Account account = (Account) value;
            setText(account.getName() + " (余额: ¥" + String.format("%.2f", account.getBalance()) + ")");
        }

        return this;
    }
});


        for (Account account : accountingService.getAllAccounts()) {
            accountComboBox.addItem(account);
        }
        panel.add(accountComboBox, gbc);

        // Category
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("分类:"), gbc);
        gbc.gridx = 1;
        JComboBox<Category> categoryComboBox = new JComboBox<>();
        // After creating categoryComboBox, add this custom renderer
categoryComboBox.setRenderer(new DefaultListCellRenderer() {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
            boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        if (value instanceof Category) {
            Category category = (Category) value;
            String typeText = category.getType() == CategoryType.INCOME ? "收入" : "支出";
            setText(category.getIcon() + " " + category.getName() + " (" + typeText + ")");
        }

        return this;
    }
});

        updateCategoryComboBox(categoryComboBox, expenseRadio.isSelected() ?
                CategoryType.EXPENSE : CategoryType.INCOME);

        incomeRadio.addActionListener(e -> updateCategoryComboBox(categoryComboBox, CategoryType.INCOME));
        expenseRadio.addActionListener(e -> updateCategoryComboBox(categoryComboBox, CategoryType.EXPENSE));

        panel.add(categoryComboBox, gbc);

        // Description
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("描述:"), gbc);
        gbc.gridx = 1;
        JTextField descriptionField = new JTextField(15);
        panel.add(descriptionField, gbc);

        // Date time
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("日期时间:"), gbc);
        gbc.gridx = 1;
        JTextField dateTimeField = new JTextField(java.time.LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), 15);
        panel.add(dateTimeField, gbc);

        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("确认添加");
        confirmButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Account selectedAccount = (Account) accountComboBox.getSelectedItem();
                Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
                String description = descriptionField.getText();
                TransactionType type = incomeRadio.isSelected() ?
                        TransactionType.INCOME : TransactionType.EXPENSE;

                if (selectedAccount != null && selectedCategory != null) {
                    accountingService.addTransaction(amount, selectedAccount.getId(),
                            selectedCategory.getId(), description, type);
                    updateMainDashboard();
                    updateTransactionsTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "请选择账户和分类！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的金额！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void updateCategoryComboBox(JComboBox<Category> comboBox, CategoryType type) {
        comboBox.removeAllItems();
        for (Category category : accountingService.getAllCategories()) {
            if (category.getType() == type) {
                comboBox.addItem(category);
            }
        }
    }

    private void editSelectedAccount() {
        Account selectedAccount = accountsList.getSelectedValue();
        if (selectedAccount == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个账户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "编辑账户", true);
        dialog.setSize(350, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("账户名称:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(selectedAccount.getName(), 15);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("账户余额:"), gbc);
        gbc.gridx = 1;
        JTextField balanceField = new JTextField(String.valueOf(selectedAccount.getBalance()), 15);
        panel.add(balanceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("货币类型:"), gbc);
        gbc.gridx = 1;
        JTextField currencyField = new JTextField(selectedAccount.getCurrency(), 15);
        panel.add(currencyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("保存修改");
        confirmButton.addActionListener(e -> {
            try {
                selectedAccount.setName(nameField.getText());
                // 注意：实际应用中应通过交易记录调整余额，而不是直接设置
                // 这里为了简化演示直接设置
                selectedAccount.setBalance(Double.parseDouble(balanceField.getText()));
                updateAccountsList();
                updateMainDashboard();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的数字格式！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedAccount() {
        Account selectedAccount = accountsList.getSelectedValue();
        if (selectedAccount == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个账户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除账户 \"" + selectedAccount.getName() + "\" 吗？这将同时删除与此账户相关的所有交易记录。",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            accountingService.removeAccount(selectedAccount.getId());
            updateAccountsList();
            updateMainDashboard();
            updateTransactionsTable();
        }
    }

    private void editSelectedCategory() {
        Category selectedCategory = categoriesList.getSelectedValue();
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个分类！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "编辑分类", true);
        dialog.setSize(350, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("分类名称:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(selectedCategory.getName(), 15);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("图标:"), gbc);
        gbc.gridx = 1;
        JTextField iconField = new JTextField(selectedCategory.getIcon(), 15);
        panel.add(iconField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("类型:"), gbc);
        gbc.gridx = 1;
        JComboBox<CategoryType> typeComboBox = new JComboBox<>(CategoryType.values());
        typeComboBox.setSelectedItem(selectedCategory.getType());
        panel.add(typeComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = new JButton("保存修改");
        confirmButton.addActionListener(e -> {
            // In a real application, you should update the category information
            JOptionPane.showMessageDialog(dialog, "分类信息已更新（演示功能）");
            updateCategoriesList();
            dialog.dispose();
        });
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedCategory() {
        Category selectedCategory = categoriesList.getSelectedValue();
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个分类！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除分类 \"" + selectedCategory.getName() + "\" 吗？",
                "确认删除", JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            accountingService.removeCategory(selectedCategory.getId());
            updateCategoriesList();
        }
    }

    private void updateMainDashboard() {
        // Update total assets and account count
        List<Account> accounts = accountingService.getAllAccounts();
        double totalAssets = accounts.stream().mapToDouble(Account::getBalance).sum();
        totalAssetsLabel.setText(String.format("总资产: ¥%,.2f", totalAssets));
        accountCountLabel.setText("账户数: " + accounts.size());

        // Update monthly income and expense (simplified, should filter by current month in real app)
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        Map<String, Double> incomeSummary = accountingService.getSummaryByCategory(
                CategoryType.INCOME, startOfMonth, endOfMonth);
        Map<String, Double> expenseSummary = accountingService.getSummaryByCategory(
                CategoryType.EXPENSE, startOfMonth, endOfMonth);

        double monthlyIncome = incomeSummary.values().stream().mapToDouble(Double::doubleValue).sum();
        double monthlyExpense = expenseSummary.values().stream().mapToDouble(Double::doubleValue).sum();

        monthlyIncomeLabel.setText(String.format("本月收入: ¥%,.2f", monthlyIncome));
        monthlyExpenseLabel.setText(String.format("本月支出: ¥%,.2f", monthlyExpense));
        balanceLabel.setText(String.format("结余: ¥%,.2f", monthlyIncome - monthlyExpense));

        // Update recent transactions table
        updateRecentTransactionsTable();
    }

    private void updateRecentTransactionsTable() {
        transactionsTableModel.setRowCount(0);
        List<Transaction> transactions = accountingService.getTransactionsByDateRange(
                LocalDate.now().minusDays(30), LocalDate.now());

        // Limit to show only the 5 most recent records
        transactions.stream().limit(5).forEach(transaction -> {
            Category category = accountingService.getAllCategories().stream()
                    .filter(c -> c.getId().equals(transaction.getCategoryId()))
                    .findFirst().orElse(null);

            Object[] row = {
                    transaction.getTransactionTime().toLocalDate().toString(),
                    transaction.getType() == TransactionType.INCOME ? "收入" : "支出",
                    category != null ? category.getName() : "未知",
                    String.format("%s¥%,.2f",
                            transaction.getType() == TransactionType.INCOME ? "+" : "-",
                            transaction.getAmount()),
                    transaction.getDescription()
            };
            transactionsTableModel.addRow(row);
        });
    }

    private void updateAccountsList() {
        accountsListModel.clear();
        for (Account account : accountingService.getAllAccounts()) {
            accountsListModel.addElement(account);
        }
    }

    private void updateCategoriesList() {
        updateCategoriesList("全部");
    }

    private void updateCategoriesList(String filter) {
        categoriesListModel.clear();
        CategoryType filterType = null;

        switch (filter) {
            case "收入":
                filterType = CategoryType.INCOME;
                break;
            case "支出":
                filterType = CategoryType.EXPENSE;
                break;
        }

        for (Category category : accountingService.getAllCategories()) {
            if (filterType == null || category.getType() == filterType) {
                categoriesListModel.addElement(category);
            }
        }
    }

    private void updateTransactionsTable() {
        allTransactionsModel.setRowCount(0);
        List<Transaction> transactions = accountingService.getTransactionsByDateRange(
                LocalDate.now().minusMonths(1), LocalDate.now());

        for (Transaction transaction : transactions) {
            Category category = accountingService.getAllCategories().stream()
                    .filter(c -> c.getId().equals(transaction.getCategoryId()))
                    .findFirst().orElse(null);

            Account account = accountingService.getAllAccounts().stream()
                    .filter(a -> a.getId().equals(transaction.getAccountId()))
                    .findFirst().orElse(null);

            Object[] row = {
                    transaction.getId(), // ID column (hidden)
                    transaction.getTransactionTime().toLocalDate().toString(),
                    transaction.getType() == TransactionType.INCOME ? "收入" : "支出",
                    category != null ? category.getName() : "未知",
                    account != null ? account.getName() : "未知",
                    String.format("%s¥%,.2f",
                            transaction.getType() == TransactionType.INCOME ? "+" : "-",
                            transaction.getAmount()),
                    transaction.getDescription()
            };
            allTransactionsModel.addRow(row);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainGUI().setVisible(true);
        });
    }
}
