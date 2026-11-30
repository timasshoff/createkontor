package com.timder.kontor.game.ui;

import com.lowdragmc.lowdraglib2.gui.sync.bindings.impl.DataBindingBuilder;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.util.UISoundUtils;
import com.timder.kontor.config.CompanyConfig;
import com.timder.kontor.config.EconomyConfig;
import com.timder.kontor.core.company.Company;
import com.timder.kontor.core.company.financial.Money;
import com.timder.kontor.core.company.legalform.LegalForms;
import com.timder.kontor.core.company.order.Order;
import com.timder.kontor.core.company.order.OrderPhase;
import com.timder.kontor.core.company.order.OrderRules;
import com.timder.kontor.core.company.request.Request;
import com.timder.kontor.data.KontorData;
import com.timder.kontor.game.CompanySavedData;
import com.timder.kontor.game.EconomySavedData;
import com.timder.kontor.game.block.company.CompanyBlockSupport;
import com.timder.kontor.game.network.S2CActionResult;
import com.timder.kontor.game.network.ToastPayload;
import com.timder.kontor.game.ui.element.UiPaper;
import com.timder.kontor.game.ui.element.UiStyles;
import com.timder.kontor.util.ComponentFormatting;
import com.timder.kontor.util.LicenseNames;
import com.timder.kontor.util.ObservableList;
import com.timder.kontor.util.ObservableValue;
import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class NotebookUi {

    private enum Chapter {
        TITLE,
        REQUESTS,
        ORDERS
    }

    private record Page(Chapter chapter, int index) {}

    private record Info(String name, Money balance, String legalFormId, long day) {}

    private static final int REQUESTS_PER_PAGE = 2;
    private static final int ORDERS_PER_PAGE = 5;

    public static ModularUI create(Player player) {
        if (player.level().isClientSide()) {
            UISoundUtils.playSound(SoundEvents.BOOK_PAGE_TURN);
        }

        ObservableValue<Info> info = new ObservableValue<>(null);
        ObservableList<Request> requests = new ObservableList<>();
        ObservableList<Order> orders = new ObservableList<>();
        Page[] current = {new Page(Chapter.TITLE, 0)};

        UIElement book = new UIElement()
                .layout(layout -> layout.width(200)
                        .height(237)
                        .paddingLeft(28)
                        .paddingTop(13)
                        .paddingRight(13)
                        .paddingBottom(13)
                        .gapAll(4))
                .style(UiStyles.NOTEBOOK);

        UIElement page = new UIElement()
                .layout(layout ->
                        layout.flexDirection(FlexDirection.COLUMN).flexGrow(1).gapAll(4));

        Button prev = UiPaper.button(Component.literal("<"));
        prev.layout(layout -> layout.width(24).height(14));
        Button next = UiPaper.button(Component.literal(">"));
        next.layout(layout -> layout.width(24).height(14));
        Label pageLabel = UiPaper.secondary(Component.empty(), Horizontal.CENTER);
        pageLabel.layout(layout -> layout.flexGrow(1));

        Button skipRequests = UiPaper.button(Component.translatable("ui.createkontor.notebook.chapter.requests"));
        skipRequests.layout(
                layout -> layout.flexBasis(0).flexGrow(1).minWidth(0).height(14));
        skipRequests.style(style -> style.tooltips(Component.translatable("ui.createkontor.notebook.skip.requests")));
        Button skipOrders = UiPaper.button(Component.translatable("ui.createkontor.notebook.chapter.orders"));
        skipOrders.layout(layout -> layout.flexBasis(0).flexGrow(1).minWidth(0).height(14));
        skipOrders.style(style -> style.tooltips(Component.translatable("ui.createkontor.notebook.skip.orders")));

        prev.setOnClick(
                e -> turn(-1, requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders));
        next.setOnClick(
                e -> turn(1, requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders));

        skipRequests.setOnClick(e -> jump(
                Chapter.REQUESTS,
                requests,
                orders,
                info,
                current,
                page,
                pageLabel,
                prev,
                next,
                skipRequests,
                skipOrders));
        skipOrders.setOnClick(e -> jump(
                Chapter.ORDERS,
                requests,
                orders,
                info,
                current,
                page,
                pageLabel,
                prev,
                next,
                skipRequests,
                skipOrders));

        book.addEventListener(UIEvents.MOUSE_WHEEL, event -> {
            if (event.deltaY > 0) {
                turn(-1, requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
            } else if (event.deltaY < 0) {
                turn(1, requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
            }
            event.stopPropagation();
        });

        requests.addListener(() -> {
            if (current[0].chapter() != Chapter.ORDERS) {
                show(requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
            }
        });
        orders.addListener(() -> {
            if (current[0].chapter() != Chapter.REQUESTS) {
                show(requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
            }
        });
        info.addListener(() -> {
            if (current[0].chapter() == Chapter.TITLE) {
                show(requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
            }
        });

        book.addSyncValue(DataBindingBuilder.tagS2C(() -> infoToTag(player))
                .onRemoteSyncReceived(tag -> {
                    info.set(tagToInfo((CompoundTag) tag));
                })
                .build()
                .getSyncValue());
        book.addSyncValue(DataBindingBuilder.tagS2C(() -> getRequestsTag(player))
                .onRemoteSyncReceived(tag -> {
                    requests.set(KontorDeskBoundUi.tagToRequests(tag).stream()
                            .filter(request -> !request.hasExpired())
                            .toList());
                })
                .build()
                .getSyncValue());
        book.addSyncValue(DataBindingBuilder.tagS2C(() -> getOrdersTag(player))
                .onRemoteSyncReceived(tag -> orders.set(KontorDeskBoundUi.tagToOrders(tag).stream()
                        .filter(order -> !order.isFullyDelivered())
                        .sorted(Comparator.comparingLong(Order::remainingDeadlineTicks)
                                .thenComparingLong(Order::remainingGracePeriodTicks)
                                .thenComparingLong(Order::getNumber))
                        .toList()))
                .build()
                .getSyncValue());

        page.onMessage(
                "c2s_accept_request", tag -> ToastPayload.send(player, acceptRequest(player, tag.getLong("Number"))));

        UIElement pageRow = new UIElement()
                .layout(layout -> layout.flexDirection(FlexDirection.ROW)
                        .alignItems(AlignItems.CENTER)
                        .gapAll(4));
        pageRow.addChildren(prev, pageLabel, next);
        UIElement skipRow = new UIElement()
                .layout(layout -> layout.flexDirection(FlexDirection.ROW).gapAll(4));
        skipRow.addChildren(skipRequests, skipOrders);
        UIElement navigation = new UIElement()
                .layout(layout -> layout.flexDirection(FlexDirection.COLUMN).gapAll(2));
        navigation.addChildren(pageRow, skipRow);

        show(requests, orders, info, current, page, pageLabel, prev, next, skipRequests, skipOrders);
        book.addChildren(page, navigation);
        return new ModularUI(UiStyles.ui(book), player);
    }

    private static void show(
            ObservableList<Request> requests,
            ObservableList<Order> orders,
            ObservableValue<Info> info,
            Page[] current,
            UIElement pageElement,
            Label pageLabel,
            Button prev,
            Button next,
            Button skipRequests,
            Button skipOrders) {
        int requestCount = requests.get().size();
        int orderCount = orders.get().size();
        Page page = clamp(current[0], requestCount, orderCount);
        current[0] = page;
        int exact = exactPage(page, requestCount, orderCount);
        int pagesInChapter = getPagesOf(page.chapter(), requestCount, orderCount);

        pageElement.clearAllChildren();
        switch (page.chapter()) {
            case TITLE -> titlePage(pageElement, info, requestCount, orderCount);
            case REQUESTS -> requestsPage(pageElement, requests.get(), page.index());
            case ORDERS -> ordersPage(pageElement, orders.get(), page.index());
        }

        pageLabel.setText(
                page.chapter() == Chapter.TITLE
                        ? Component.translatable("ui.createkontor.notebook.chapter.title")
                        : Component.translatable(
                                "ui.createkontor.notebook.page",
                                Component.translatable("ui.createkontor.notebook.chapter."
                                        + page.chapter().toString().toLowerCase()),
                                page.index() + 1,
                                pagesInChapter));
        prev.setActive(exact > 0);
        next.setActive(exact < totalPages(requestCount, orderCount) - 1);
        skipRequests.setActive(page.chapter() != Chapter.REQUESTS);
        skipOrders.setActive(page.chapter() != Chapter.ORDERS);
    }

    private static void titlePage(UIElement page, ObservableValue<Info> info, int requests, int orders) {
        Info value = info.get();
        if (value == null) {
            return;
        }

        page.addChild(UiPaper.heading(Component.literal(value.name()), Horizontal.LEFT));
        page.addChild(UiPaper.doubleDivider());

        page.addChild(UiPaper.paragraphPrimary(
                Component.translatable("ui.createkontor.notebook.day", Component.literal(String.valueOf(value.day()))),
                Horizontal.LEFT));
        page.addChild(UiPaper.simpleDivider());

        page.addChild(UiPaper.paragraphPrimary(
                Component.literal(ChatFormatting.stripFormatting(
                        Component.translatable("legal_forms.createkontor." + value.legalFormId())
                                .getString())),
                Horizontal.LEFT));
        page.addChild(UiPaper.labelValue(
                Component.translatable("ui.createkontor.notebook.balance"),
                ComponentFormatting.moneyColored(value.balance())));
        page.addChild(UiPaper.simpleDivider());

        page.addChild(UiPaper.labelValue(
                Component.translatable("ui.createkontor.notebook.open_requests"),
                Component.literal(String.valueOf(requests))));
        page.addChild(UiPaper.labelValue(
                Component.translatable("ui.createkontor.notebook.open_orders"),
                Component.literal(String.valueOf(orders))));
    }

    private static void requestsPage(UIElement page, List<Request> requests, int index) {
        if (requests.isEmpty()) {
            page.addChild(UiPaper.paragraphSecondary(
                    Component.translatable("ui.createkontor.notebook.no_requests"), Horizontal.LEFT));
            return;
        }

        int from = Math.min(requests.size(), index * REQUESTS_PER_PAGE);
        int to = Math.min(requests.size(), from + REQUESTS_PER_PAGE);
        for (int i = from; i < to; i++) {
            Request request = requests.get(i);
            if (i > from) {
                page.addChild(UiPaper.simpleDivider());
            }
            Item item = BuiltInRegistries.ITEM.get(
                    ResourceLocation.parse(request.getProduct().value()));

            UIElement card = new UIElement()
                    .layout(layout -> layout.flexDirection(FlexDirection.COLUMN).gapAll(2));

            // Row 1: item, name, total price
            UIElement top = new UIElement()
                    .layout(layout -> layout.flexDirection(FlexDirection.ROW)
                            .alignItems(AlignItems.CENTER)
                            .gapAll(4));
            top.addChild(UiPaper.itemSlot().setItem(new ItemStack(item, request.getQuantity())));
            top.addChild(UiPaper.paragraphPrimary(
                            Component.literal(request.getQuantity() + "× ").append(item.getDescription()),
                            Horizontal.LEFT)
                    .textStyle(style -> style.textAlignVertical(Vertical.CENTER))
                    .layout(layout -> layout.widthAuto().flexBasis(0).flexGrow(1)));
            top.addChild(UiPaper.primary(
                    ComponentFormatting.moneyColored(Money.fromDollar(request.getUnitPrice() * request.getQuantity())),
                    Horizontal.RIGHT));
            card.addChildren(top);

            // Row 2: unit price
            card.addChild(UiPaper.secondary(
                    Component.translatable(
                            "ui.createkontor.notebook.request.unit_price",
                            ComponentFormatting.moneyColored(Money.fromDollar(request.getUnitPrice()))),
                    Horizontal.LEFT));

            // Row 3: offer time left, deadline right
            long expiresOfferAtTick = KontorDeskBoundUi.clientTick() + request.remainingOfferTicks();
            Label offerTime = UiPaper.secondary(
                    Component.translatable(
                            "ui.createkontor.notebook.request.offer_time",
                            ComponentFormatting.ticks(request.remainingOfferTicks())),
                    Horizontal.LEFT);
            offerTime.layout(layout -> layout.flexBasis(0).flexGrow(1).minWidth(0));
            offerTime.addEventListener(
                    UIEvents.TICK,
                    event -> offerTime.setText(UiPaper.adapt(Component.translatable(
                            "ui.createkontor.notebook.request.offer_time",
                            ComponentFormatting.ticks(
                                    Math.max(0, expiresOfferAtTick - KontorDeskBoundUi.clientTick()))))));
            Label deadline = UiPaper.secondary(
                    Component.translatable(
                            "ui.createkontor.notebook.request.deadline",
                            ComponentFormatting.ticks(request.getDeadlineTicks())),
                    Horizontal.RIGHT);
            deadline.layout(layout -> layout.flexBasis(0).flexGrow(1).minWidth(0));
            UIElement times = new UIElement()
                    .layout(layout -> layout.flexDirection(FlexDirection.ROW).gapAll(4));
            times.addChildren(offerTime, deadline);
            card.addChildren(times);

            // Row 4: accept button in its own row
            Button accept = UiPaper.button(Component.translatable("ui.createkontor.notebook.request.accept"));
            accept.setOnClick(e -> {
                CompoundTag tag = new CompoundTag();
                tag.putLong("Number", request.getNumber());
                page.sendMessage("c2s_accept_request", tag);
                UISoundUtils.playSound(UiPaper.CONFIRM);
            });
            accept.layout(layout -> layout.widthPercent(100).height(14));
            card.addChild(accept);

            page.addChild(card);
        }
    }

    private static void ordersPage(UIElement page, List<Order> orders, int index) {
        if (orders.isEmpty()) {
            page.addChild(UiPaper.paragraphSecondary(
                    Component.translatable("ui.createkontor.notebook.no_orders"), Horizontal.LEFT));
            return;
        }

        int from = Math.min(orders.size(), index * ORDERS_PER_PAGE);
        int to = Math.min(orders.size(), from + ORDERS_PER_PAGE);
        for (int i = from; i < to; i++) {
            Order order = orders.get(i);
            if (i > from) {
                page.addChild(UiPaper.simpleDivider());
            }

            ItemStack stack = BuiltInRegistries.ITEM
                    .get(ResourceLocation.parse(order.getProduct().value()))
                    .getDefaultInstance();
            stack.setCount(order.getQuantity());

            UIElement row = new UIElement()
                    .layout(layout -> layout.flexDirection(FlexDirection.ROW)
                            .alignItems(AlignItems.CENTER)
                            .widthPercent(100)
                            .gapAll(4));
            row.addChild(UiPaper.itemSlot().setItem(stack));
            row.addChild(UiPaper.paragraphPrimary(
                            Component.empty()
                                    .append(Component.literal(order.getPhase() == OrderPhase.GRACE_PERIOD ? "⚠ " : "")
                                            .withStyle(
                                                    order.getPhase() == OrderPhase.GRACE_PERIOD
                                                            ? ChatFormatting.RED
                                                            : ChatFormatting.RESET))
                                    .append(ComponentFormatting.quantityWithStacks(
                                            order.getQuantity(), stack.getMaxStackSize()))
                                    .append(Component.literal(" "
                                            + Component.translatable(stack.getDescriptionId())
                                                    .getString()))
                                    .append(Component.literal(" (#" + order.getNumber() + ")")
                                            .withStyle(ChatFormatting.DARK_GRAY)),
                            Horizontal.LEFT)
                    .layout(layout ->
                            layout.flexBasis(0).flexGrow(1).flexShrink(1).minWidth(0)));
            page.addChild(row);
        }
    }

    private static void turn(
            int delta,
            ObservableList<Request> requests,
            ObservableList<Order> orders,
            ObservableValue<Info> info,
            Page[] current,
            UIElement pageElement,
            Label pageLabel,
            Button prev,
            Button next,
            Button skipRequests,
            Button skipOrders) {
        int exactPage =
                exactPage(current[0], requests.get().size(), orders.get().size()) + delta;
        if (exactPage < 0
                || exactPage >= totalPages(requests.get().size(), orders.get().size())) {
            return;
        }
        current[0] = pageAt(exactPage, requests.get().size(), orders.get().size());
        UISoundUtils.playSound(SoundEvents.BOOK_PAGE_TURN);
        show(requests, orders, info, current, pageElement, pageLabel, prev, next, skipRequests, skipOrders);
    }

    private static void jump(
            Chapter chapter,
            ObservableList<Request> requests,
            ObservableList<Order> orders,
            ObservableValue<Info> info,
            Page[] current,
            UIElement pageElement,
            Label pageLabel,
            Button prev,
            Button next,
            Button skipRequests,
            Button skipOrders) {
        current[0] = new Page(chapter, 0);
        UISoundUtils.playSound(SoundEvents.BOOK_PAGE_TURN);
        show(requests, orders, info, current, pageElement, pageLabel, prev, next, skipRequests, skipOrders);
    }

    // Helper

    private static Page clamp(Page page, int requests, int orders) {
        return new Page(page.chapter(), Math.min(page.index(), getPagesOf(page.chapter(), requests, orders) - 1));
    }

    private static int getPagesOf(Chapter chapter, int requests, int orders) {
        return switch (chapter) {
            case TITLE -> 1;
            case REQUESTS -> Math.max(1, Math.ceilDiv(requests, REQUESTS_PER_PAGE));
            case ORDERS -> Math.max(1, Math.ceilDiv(orders, ORDERS_PER_PAGE));
        };
    }

    private static int exactPage(Page page, int requests, int orders) {
        int flat = page.index();
        for (Chapter chapter : Chapter.values()) {
            if (chapter == page.chapter()) {
                break;
            }
            flat += getPagesOf(chapter, requests, orders);
        }
        return flat;
    }

    private static int totalPages(int requests, int orders) {
        int total = 0;
        for (Chapter chapter : Chapter.values()) {
            total += getPagesOf(chapter, requests, orders);
        }
        return total;
    }

    private static Page pageAt(int flat, int requests, int orders) {
        for (Chapter chapter : Chapter.values()) {
            int pages = getPagesOf(chapter, requests, orders);
            if (flat < pages) {
                return new Page(chapter, flat);
            }
            flat -= pages;
        }
        throw new IllegalArgumentException("Page is out of bounds");
    }

    private static Optional<Company> companyOf(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return Optional.empty();
        }
        return CompanySavedData.get(serverPlayer.getServer()).getRegistry().companyOf(serverPlayer.getUUID());
    }

    private static Tag getRequestsTag(Player player) {
        return companyOf(player)
                .map(company -> KontorDeskBoundUi.requestsToTag(
                        company.requestBoard().allOpenRequests(), player.level().getGameTime()))
                .orElseGet(ListTag::new);
    }

    private static Tag getOrdersTag(Player player) {
        return companyOf(player)
                .map(company -> KontorDeskBoundUi.ordersToTag(
                        company.orderBook().allOrders(), player.level().getGameTime()))
                .orElseGet(ListTag::new);
    }

    private static Tag infoToTag(Player player) {
        Company company = companyOf(player).orElse(null);
        if (company == null) {
            return new CompoundTag();
        }

        CompoundTag tag = new CompoundTag();
        tag.putString("Name", company.name());
        tag.putLong("BalanceCents", company.account().getBalance().cents());
        tag.putString(
                "LegalFormId",
                company.legalForm(CompanyConfig.toCompanyParams(new LegalForms(KontorData.getLegalFormDefinitions())))
                        .id());
        tag.putLong("Day", EconomySavedData.get(player.getServer()).getEconomy().currentDay());
        return tag;
    }

    private static Info tagToInfo(CompoundTag tag) {
        return new Info(
                tag.getString("Name"),
                Money.ofCents(tag.getLong("BalanceCents")),
                tag.getString("LegalFormId"),
                tag.getLong("Day"));
    }

    private static Optional<S2CActionResult> acceptRequest(Player player, long number) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return S2CActionResult.illegalEnvironment();
        }
        MinecraftServer server = serverPlayer.getServer();
        Company company = companyOf(player).orElse(null);
        if (company == null) {
            return S2CActionResult.error(
                    ComponentFormatting.errorTranslatable(CompanyBlockSupport.MESSAGE_COMPANY_GONE));
        }

        Order order;
        try {
            order = company.acceptRequest(
                    number,
                    CompanyConfig.toCompanyParams(new LegalForms(KontorData.getLegalFormDefinitions())),
                    EconomyConfig.toRequestParams());
        } catch (IllegalStateException e) {
            return S2CActionResult.error(Component.translatable(
                    "message.createkontor.kontor_desk.request_accepting_failed",
                    ComponentFormatting.highlightError("#" + number),
                    ComponentFormatting.error(e.getMessage())));
        }
        CompanySavedData.get(server).setDirty();
        return S2CActionResult.success(Component.translatable(
                "message.createkontor.kontor_desk.request_accepted",
                ComponentFormatting.highlightStandard("#" + order.getNumber()),
                ComponentFormatting.highlightStandard(order.getQuantity() + "×"),
                LicenseNames.itemName(order.getProduct()),
                ComponentFormatting.moneyPositive(OrderRules.fullValue(order))));
    }
}
