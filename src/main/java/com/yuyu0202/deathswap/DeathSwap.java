package com.yuyu0202.deathswap;

import java.util.HashMap;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public final class DeathSwap extends JavaPlugin {
    private final HashMap<Player, Player> playerPairs = new HashMap<>();
    private int swapTime = 300;
    private BukkitRunnable currentTask;

    @Override
    public void onEnable() {
        getLogger().info("DeathSwap Plugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("DeathSwap Plugin disabled!");
        if (currentTask != null) {
            currentTask.cancel();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("deathswap")) {
            if (args.length < 1) {
                sender.sendMessage("Usage: /deathswap <add|start|stop|config>");
                return true;
            }

            if (args[0].equalsIgnoreCase("clear")) {
                handleClearCommand(sender);
                return true;
            }

            switch (args[0].toLowerCase()) {
                case "add":
                    handleAddCommand(sender, args);
                    break;
                case "start":
                    handleStartCommand(sender);
                    break;
                case "stop":
                    handleStopCommand(sender);
                    break;
                case "config":
                    handleConfigCommand(sender, args);
                    break;
                case "delete":
                    handleDeleteCommand(sender, args);
                    break;
                default:
                    sender.sendMessage("Unknown command. Usage: /deathswap <add|start|stop|config>");
                    break;
            }
            return true;
        }
        return false;
    }

    private void handleAddCommand(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /deathswap add <player1> <player2>");
            return;
        }

        Player player1 = Bukkit.getPlayer(args[1]);
        Player player2 = Bukkit.getPlayer(args[2]);

        if (player1 == null || player2 == null) {
            sender.sendMessage("One or both players are not online.");
            return;
        }

        playerPairs.put(player1, player2);
        sender.sendMessage(player1.getName() + " and " + player2.getName() + " are now paired for DeathSwap.");
    }

    private void handleStartCommand(CommandSender sender) {
        if (playerPairs.isEmpty()) {
            sender.sendMessage("There are no player pairs to start DeathSwap.");
            return;
        }

        sender.sendMessage("DeathSwap is starting with " + playerPairs.size() + " pairs!");
        if (currentTask != null) {
            sender.sendMessage("DeathSwap is already running. Use /deathswap stop to stop it.");
            return;
        }

        currentTask = new BukkitRunnable() {
            private int countdown = swapTime;

            @Override
            public void run() {
                if (countdown > 0) {
                    if (countdown <= 5) {
                        Bukkit.broadcastMessage("Swapping in " + countdown + " seconds...");
                    }
                    countdown--;
                } else {
                    for (HashMap.Entry<Player, Player> entry : playerPairs.entrySet()) {
                        Player player1 = entry.getKey();
                        Player player2 = entry.getValue();

                        if (player1.isOnline() && player2.isOnline()) {
                            Location loc1 = player1.getLocation();
                            Location loc2 = player2.getLocation();

                            player1.teleport(loc2);
                            player2.teleport(loc1);

                            player1.sendMessage("You have been swapped!");
                            player2.sendMessage("You have been swapped!");
                        }
                    }
                    countdown = swapTime;
                }
            }
        };
        currentTask.runTaskTimer(this, 0L, 20L);
        sender.sendMessage("DeathSwap has started!");
    }

    private void handleStopCommand(CommandSender sender) {
        if (currentTask != null) {
            currentTask.cancel();
            currentTask = null;
            sender.sendMessage("DeathSwap has been stopped.");
        } else {
            sender.sendMessage("There is no DeathSwap currently running.");
        }
    }

    private void handleConfigCommand(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /deathswap config <time> <value>");
            return;
        }

        if (args[1].equalsIgnoreCase("time")) {
            try {
                swapTime = Integer.parseInt(args[2]);
                sender.sendMessage("Swap time has been set to " + swapTime + " seconds.");
            } catch (NumberFormatException e) {
                sender.sendMessage("Invalid time value.");
            } catch (Exception exception) {
                sender.sendMessage("An error has occurred.");
                getLogger().warning("[DeathSwap] An error occurred while running the command: " + exception);
            }
        }
    }

    private void handleDeleteCommand(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage("Usage: /deathswap delete <player1> <player2>");
            return;
        }
        if (currentTask != null) {
            sender.sendMessage("This operation cannot be performed while DeathSwap is running.");
            return;
        }
        try {
            playerPairs.remove(Bukkit.getPlayer(args[1]));
        } catch (Exception e) {
            try {
                playerPairs.remove(Bukkit.getPlayer(args[2]));
            } catch (Exception exception) {
                sender.sendMessage("An error has occurred.");
                getLogger().warning("[DeathSwap] An error occurred while running the command: " + exception);
                return;
            }
        }
        sender.sendMessage("Pair deleted successfully.");
    }

    private void handleClearCommand(CommandSender sender) {
        if (currentTask != null) {
            sender.sendMessage("This operation cannot be performed while DeathSwap is running.");
            return;
        }
        try {
            playerPairs.clear();
        } catch (Exception exception) {
            sender.sendMessage("An error has occurred.");
            getLogger().warning("[DeathSwap] An error occurred while running the command: " + exception);
            return;
        }
        sender.sendMessage("All pairs have been cleared successfully.");
    }
}
