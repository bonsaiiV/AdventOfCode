A_1 = var('A_1')
A_2 = var('A_2')
B_1 = var('B_1')
B_2 = var('B_2')
C_1 = var('C_1')
C_2 = var('C_2')
D_1 = var('D_1')
D_2 = var('D_2')
E_1 = var('E_1')
E_2 = var('E_2')
SHOVEL_1 = var('SHOVEL_1')
SHOVEL_2 = var('SHOVEL_2')
F_1 = var('F_1')
F_2 = var('F_2')
print(solve([
A_1 == 10606,
B_1 == A_1 +17,
C_1 == D_1 -91,
E_1 == 10379,
2 * SHOVEL_1 == F_1 + C_1,
F_1 == 9960,
2 * D_1 == E_1 + B_1,
], SHOVEL_1))
print(solve([
A_2 == 10606,
B_2 == A_2 -161,
C_2 == D_2 +60,
E_2 == 10379,
2 * SHOVEL_2 == F_2 + C_2,
F_2 == 9960,
2 * D_2 == E_2 + B_2,
], SHOVEL_2))
