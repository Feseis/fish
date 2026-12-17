# 第 7 章 Lambda 和 Stream（Item 42–48）

- 更新时间：2026-12-04
- 用途：Effective Java 第 3 版审查条目库；每条 10–20 行，不整段抄书。

## Item 42 优先使用 lambda 而非匿名类 > Prefer lambdas to anonymous classes
- 强度：情境权衡
- 标签：lambda、匿名类、函数式接口
- 规则：单抽象方法接口的实现优先用 lambda；需要 this/多方法/状态时用匿名类或具名类。
- 为什么：更简洁、可读、减少样板；类型推断更自然。
- 适用：回调、排序比较器、事件处理器。
- 例外/权衡：lambda 中 this 指向外部实例；需要递归/调试栈/序列化时用具名类。
- 反例：`Collections.sort(list, new Comparator<String>() { public int compare(...) {...} });`
- 正例：`list.sort(Comparator.comparing(String::length));`

## Item 43 优先使用方法引用而非 lambda > Prefer method references to lambdas
- 强度：情境权衡
- 标签：方法引用、lambda、可读性
- 规则：lambda 只是调用已有方法时，优先方法引用。
- 为什么：更短、更直接表达意图；减少参数名噪音。
- 适用：`::` 能直接对应的方法调用。
- 例外/权衡：需要传参/组合逻辑时 lambda 更清晰；方法引用重载可能引起歧义。
- 反例：`map(x -> Foo.bar(x))`
- 正例：`map(Foo::bar)`

## Item 44 优先使用标准函数式接口 > Favor the use of standard functional interfaces
- 强度：情境权衡
- 标签：函数式接口、java.util.function
- 规则：能用 `java.util.function` 标准接口就不要自定义函数式接口。
- 为什么：标准接口可互操作、可读、减少 API 面积；JVM 可优化。
- 适用：`Function`、`Supplier`、`Consumer`、`Predicate`、`UnaryOperator` 等。
- 例外/权衡：需要语义化名称/默认方法/受检异常时自定义；自定义接口应加 `@FunctionalInterface`。
- 反例：自定义 `interface StringTransformer { String apply(String s); }` 与 Function 重复。
- 正例：`Function<String, Integer> f = String::length;`

## Item 45 谨慎使用 Stream > Use streams judiciously
- 强度：情境权衡
- 标签：Stream、可读性、性能
- 规则：Stream 适合转换/过滤/聚合；复杂控制流、需要索引/状态/提前返回时用循环。
- 为什么：滥用 Stream 会降低可读性、增加调试难度、产生额外分配。
- 适用：集合管道、分组统计、函数式转换。
- 例外/权衡：简单循环往往更清晰；热点路径需测量；不要为用 Stream 而用 Stream。
- 反例：嵌套三层 flatMap + 副作用 + 复杂条件。
- 正例：`orders.stream().filter(Order::isPaid).map(Order::total).reduce(BigDecimal.ZERO, BigDecimal::add)`

## Item 46 优先使用无副作用的函数 > Prefer side-effect-free functions in streams
- 强度：情境权衡
- 标签：Stream、副作用、forEach
- 规则：Stream 管道中的函数应无副作用；不要在 `forEach` 中修改外部状态。
- 为什么：副作用破坏惰性求值/并行安全，结果依赖执行顺序，难以测试。
- 适用：所有 Stream 代码。
- 例外/权衡：终端操作 `forEach` 用于输出/落库是受控副作用；收集用 `collect` 而非外部 add。
- 反例：`stream.forEach(item -> list.add(item));`
- 正例：`List<Item> list = stream.collect(Collectors.toList());`

## Item 47 优先返回 Collection 而非 Stream > Prefer Collection to Stream as a return type
- 强度：情境权衡
- 标签：Stream、返回类型、API
- 规则：返回一组结果时优先 `Collection`/`List`，需要流式处理时再让调用方 `.stream()`。
- 为什么：Collection 可遍历、可 size、可重复消费；Stream 只能消费一次且部分操作受限。
- 适用：公共 API 返回值、DTO 字段。
- 例外/权衡：结果很大且调用方可能短路时可返回 Stream；内部管道中间结果用 Stream。
- 反例：`public Stream<Item> getItems()` 调用方要多次遍历时被迫收集。
- 正例：`public List<Item> getItems() { return List.copyOf(items); }`

## Item 48 谨慎使用并行流 > Use caution when making streams parallel
- 强度：情境权衡
- 标签：并行流、性能、正确性
- 规则：不要默认用 `parallelStream()`；仅在数据量大、无状态、可分割、已测量收益时使用。
- 为什么：并行流共享 ForkJoinPool，阻塞/顺序依赖/副作用会导致错误或更慢；调试困难。
- 适用：CPU 密集型、大数组/大集合、纯函数管道。
- 例外/权衡：IO 密集用异步/虚拟线程；服务端并发场景避免占用公共池。
- 反例：`list.parallelStream().forEach(this::saveToDb)`。
- 正例：先串行测量，确认瓶颈后再并行并压测。
