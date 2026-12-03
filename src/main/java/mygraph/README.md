The Graph directory is composed of 3 separate engines that support the operation of others
+ AdjListGraph is the core engine including full features that calculates cost matrix for RouteOptimizer & ParatransitScheduler
+ RouteOptimizer is the engine that solves real world problem in generating optimal route
+ ParatransitScheduler is the engines that solve real world problem in determining transit schedule that meet certain constraints & requirements

The ParatransitScheduler, however, currently cannot resolve Maximum Ride Time (MRT) constraints for a particular passenger. This issue can be resolved by backtracking the heuristic greedy loop to look ahead for Maximum Ride Time constraints. This extension will be added in the future.
