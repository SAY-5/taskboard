import { test, expect } from '@playwright/test';

test('a new board shows the default columns', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'My Board' })).toBeVisible();
  await expect(page.getByText('To Do')).toBeVisible();
  await expect(page.getByText('In Progress')).toBeVisible();
  await expect(page.getByText('Done')).toBeVisible();
});

test('a card can be added to a column', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'My Board' })).toBeVisible();

  const firstColumn = page.locator('.column').first();
  await firstColumn.getByPlaceholder('Add a card').fill('Write the spec');
  await firstColumn.getByRole('button', { name: 'Add' }).click();

  await expect(page.getByText('Write the spec')).toBeVisible();
});

test('adding a card records an activity entry', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'My Board' })).toBeVisible();

  const firstColumn = page.locator('.column').first();
  await firstColumn.getByPlaceholder('Add a card').fill('Review the design');
  await firstColumn.getByRole('button', { name: 'Add' }).click();

  await expect(page.getByTestId('activity').getByText(/added "Review the design"/)).toBeVisible();
});
